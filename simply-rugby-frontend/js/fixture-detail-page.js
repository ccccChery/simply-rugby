(function () {
    if (window.AppChrome && typeof window.AppChrome.init === 'function') {
        window.AppChrome.init();
    }

    const API_ROOT = window.API_BASE || 'http://localhost:8000';
    const token = localStorage.getItem('token');
    const fixtureId = getEmbeddedParam('fixtureId') || getEmbeddedParam('id');
    const openEdit = getEmbeddedParam('edit') === '1';
    let fixtureDetail = null;
    let fixtureTeamOptions = [];
    let fixturePlayerOptions = [];

    const els = {
        backToFixtureListBtn: document.getElementById('backToFixtureListBtn'),
        editFixtureBtn: document.getElementById('editFixtureBtn'),
        manageSquadBtn: document.getElementById('manageSquadBtn'),
        editMatchRecordBtn: document.getElementById('editMatchRecordBtn'),
        fixtureDetailTitle: document.getElementById('fixtureDetailTitle'),
        fixtureDetailSubtitle: document.getElementById('fixtureDetailSubtitle'),
        fixtureDetailBody: document.getElementById('fixtureDetailBody'),
        feedbackModal: document.getElementById('fixtureDetailFeedbackModal'),
        feedbackTitle: document.getElementById('fixtureDetailFeedbackTitle'),
        feedbackBody: document.getElementById('fixtureDetailFeedbackBody')
    };

    bindEvents();
    loadFixture();

    function getAuthHeaders() {
        return token ? { Authorization: 'Bearer ' + token } : {};
    }

    function getEmbeddedParam(name) {
        const outerParams = new URLSearchParams(window.location.search);
        const directValue = outerParams.get(name);
        if (directValue) {
            return directValue;
        }
        const route = outerParams.get('route') || '';
        const queryIndex = route.indexOf('?');
        if (queryIndex === -1) {
            return '';
        }
        const innerParams = new URLSearchParams(route.substring(queryIndex + 1));
        return innerParams.get(name) || '';
    }

    function appRoot() {
        const path = window.location.pathname.replace(/\\/g, '/');
        const pagesIndex = path.toLowerCase().indexOf('/pages/');
        if (pagesIndex >= 0) {
            return window.location.origin + path.substring(0, pagesIndex + 1);
        }
        return window.location.origin + path.substring(0, path.lastIndexOf('/') + 1);
    }

    function rootRelative(path) {
        return appRoot() + path.replace(/^\/+/, '');
    }

    function openPerformancePage(playerId) {
        const target = 'pages/match-performance.html?fixtureId=' + encodeURIComponent(fixtureId) + '&playerId=' + encodeURIComponent(playerId);
        window.location.href = rootRelative(target);
    }

    function openModal(modalEl) {
        if (!modalEl) {
            return;
        }
        modalEl.classList.add('show');
        modalEl.style.display = 'block';
        document.body.style.overflow = 'hidden';
    }

    function closeModal(modalEl) {
        if (!modalEl) {
            return;
        }
        modalEl.classList.remove('show');
        modalEl.style.display = 'none';
        if (!document.querySelector('.modal.show')) {
            document.body.style.overflow = '';
        }
    }

    function closeAllModals() {
        document.querySelectorAll('.modal.show').forEach(closeModal);
    }

    function showFeedbackModal(title, message) {
        els.feedbackTitle.textContent = title || 'Fixture Notice';
        els.feedbackBody.textContent = message || '';
        openModal(els.feedbackModal);
    }

    function escapeHtml(text) {
        return String(text == null ? '' : text)
            .replaceAll('&', '&amp;')
            .replaceAll('<', '&lt;')
            .replaceAll('>', '&gt;')
            .replaceAll('"', '&quot;')
            .replaceAll("'", '&#39;');
    }

    function bindEvents() {
        els.backToFixtureListBtn.addEventListener('click', function () {
            window.location.href = rootRelative('pages/fixture-list.html');
        });

        els.editFixtureBtn.addEventListener('click', function () {
            openScheduleEditSection();
        });

        els.manageSquadBtn.addEventListener('click', function () {
            openSquadManagementSection();
        });

        els.editMatchRecordBtn.addEventListener('click', function () {
            openRecordEditSection();
        });

        document.addEventListener('click', function (event) {
            const perfButton = event.target.closest('.btn-open-performance');
            if (perfButton) {
                openPerformancePage(perfButton.getAttribute('data-player-id'));
                return;
            }
            if (event.target.closest('#cancelMatchRecordInlineBtn')) {
                closeRecordEditSection();
                return;
            }
            if (event.target.closest('#cancelScheduleInlineBtn')) {
                closeScheduleEditSection();
                return;
            }
            if (event.target.closest('#cancelSquadInlineBtn')) {
                closeSquadManagementSection();
                return;
            }
            const dismissButton = event.target.closest('[data-bs-dismiss="modal"]');
            if (dismissButton) {
                closeModal(dismissButton.closest('.modal'));
                return;
            }
            if (event.target.classList.contains('modal')) {
                closeModal(event.target);
            }
        });

        document.addEventListener('keydown', function (event) {
            if (event.key === 'Escape') {
                closeAllModals();
            }
        });

        document.addEventListener('submit', function (event) {
            if (event.target && event.target.id === 'fixtureScheduleInlineForm') {
                event.preventDefault();
                saveFixture();
                return;
            }
            if (event.target && event.target.id === 'fixtureSquadInlineForm') {
                event.preventDefault();
                saveFixtureSquad();
                return;
            }
            if (event.target && event.target.id === 'fixtureRecordInlineForm') {
                event.preventDefault();
                saveMatchRecord();
            }
        });
    }

    async function apiRequest(path, options) {
        const response = await fetch(API_ROOT + path, Object.assign({
            method: 'GET',
            headers: Object.assign({ Accept: 'application/json' }, getAuthHeaders())
        }, options || {}));
        let payload = null;
        try {
            payload = await response.json();
        } catch (error) {
            payload = null;
        }
        if (!response.ok) {
            throw new Error(payload && payload.msg ? payload.msg : 'Request failed.');
        }
        return payload;
    }

    async function loadFixture() {
        if (!fixtureId) {
            els.fixtureDetailBody.innerHTML = '<div class="alert alert-danger mb-0">Fixture id is missing.</div>';
            return;
        }
        try {
            const res = await apiRequest(token ? '/fixture/' + fixtureId : '/fixture/public/' + fixtureId);
            if (res.code !== 200 || !res.data) {
                els.fixtureDetailBody.innerHTML = '<div class="alert alert-danger mb-0">' + escapeHtml(res.msg || 'Unable to load this fixture.') + '</div>';
                return;
            }
            fixtureDetail = res.data;
            renderFixtureDetail(fixtureDetail);
            els.editFixtureBtn.classList.toggle('d-none', !fixtureDetail.canEditFixture);
            els.manageSquadBtn.classList.toggle('d-none', !fixtureDetail.canManageSquad);
            els.editMatchRecordBtn.classList.toggle('d-none', !fixtureDetail.canEditMatchRecord);
            if (fixtureDetail.canEditFixture) {
                await loadFixtureTeamOptions();
            }
            if (fixtureDetail.canManageSquad) {
                await loadFixturePlayerOptions(fixtureDetail.teamId);
            }
            if (openEdit) {
                if (fixtureDetail.canEditFixture) {
                    openScheduleEditSection();
                } else if (fixtureDetail.canManageSquad) {
                    openSquadManagementSection();
                } else if (fixtureDetail.canEditMatchRecord) {
                    openRecordEditSection();
                }
            }
        } catch (error) {
            els.fixtureDetailBody.innerHTML = '<div class="alert alert-danger mb-0">' + escapeHtml(error.message || 'Unable to load this fixture right now.') + '</div>';
        }
    }

    function renderFixtureDetail(detail) {
        els.fixtureDetailTitle.textContent = (detail.teamName || 'Fixture') + ' vs ' + (detail.opponent || 'Opponent');
        els.fixtureDetailSubtitle.textContent = 'Review the full match summary and squad list. Schedule assistants manage fixture arrangements and official match records, while assigned coaches update the matchday squad and player performances.';

        const showPerformanceActions = detail.canViewPerformance || detail.canEditPerformance;
        const squadRows = (detail.squadPlayers || []).map(function (player) {
            const performanceLabel = player.hasPerformance ? 'View Performance' : (detail.canEditPerformance ? 'Add Performance' : 'No Performance');
            const performanceButton = showPerformanceActions
                ? '<button type="button" class="btn btn-outline-secondary btn-sm btn-open-performance" data-player-id="' + escapeHtml(player.playerId || '') + '">' + performanceLabel + '</button>'
                : '';
            const performanceCell = showPerformanceActions
                ? '<td class="text-end">' + performanceButton + '</td>'
                : '';
            return '<tr><td><div class="fw-bold">' + escapeHtml(player.nickName || '') + '</div><div class="text-muted small">' + escapeHtml(player.memberCategory || '') + '</div></td><td>' + escapeHtml(player.position || '-') + '</td><td>' + escapeHtml(formatSquadStatusLabel(player.squadStatus)) + '</td><td>' + (player.played ? 'Yes' : 'No') + '</td><td>' + escapeHtml(player.minutesPlayed != null ? player.minutesPlayed : 0) + '</td>' + performanceCell + '</tr>';
        }).join('');
        const actionHeader = showPerformanceActions
            ? '<th class="text-end">Match Record</th>'
            : '';
        const scheduleEditorSection = detail.canEditFixture
            ? '<div class="col-12 d-none" id="fixtureScheduleEditorSection">\
                    <div class="fixture-detail-card p-4">\
                        <div class="d-flex justify-content-between align-items-center gap-3 flex-wrap mb-3">\
                            <div>\
                                <h5 class="fixture-section-title">Update Schedule</h5>\
                                <div class="fixture-section-subtitle">Adjust the assigned team, opponent, time, venue, and home or away arrangement for this scheduled fixture.</div>\
                            </div>\
                        </div>\
                        <form id="fixtureScheduleInlineForm">\
                            <input type="hidden" id="fixtureDetailId">\
                            <div class="row g-3">\
                                <div class="col-md-6"><label class="form-label">Team</label><select id="fixtureDetailTeamId" class="form-select" required></select></div>\
                                <div class="col-md-6"><label class="form-label">Opponent</label><input type="text" id="fixtureDetailOpponent" class="form-control" required></div>\
                                <div class="col-md-6"><label class="form-label">Match Date</label><input type="datetime-local" id="fixtureDetailMatchDate" class="form-control" required></div>\
                                <div class="col-md-6"><label class="form-label">Venue</label><input type="text" id="fixtureDetailVenue" class="form-control" required></div>\
                                <div class="col-md-6"><label class="form-label">Home / Away</label><select id="fixtureDetailHomeAway" class="form-select"><option value="HOME">Home</option><option value="AWAY">Away</option></select></div>\
                            </div>\
                            <div class="d-flex justify-content-end gap-2 mt-4">\
                                <button type="button" class="btn btn-outline-secondary" id="cancelScheduleInlineBtn">Cancel</button>\
                                <button type="submit" class="btn btn-primary">Save Schedule</button>\
                            </div>\
                        </form>\
                    </div>\
                </div>'
            : '';
        const squadManagementSection = detail.canManageSquad
            ? '<div class="col-12 d-none" id="fixtureSquadEditorSection">\
                    <div class="fixture-detail-card p-4">\
                        <div class="d-flex justify-content-between align-items-center gap-3 flex-wrap mb-3">\
                            <div>\
                                <h5 class="fixture-section-title">Manage Matchday Squad</h5>\
                                <div class="fixture-section-subtitle">Select the players included in this fixture and set their matchday role, position, and planned minutes.</div>\
                            </div>\
                        </div>\
                        <form id="fixtureSquadInlineForm">\
                            <div class="table-responsive">\
                                <table class="table align-middle mb-0">\
                                    <thead><tr><th style="min-width:220px;">Player</th><th style="width:170px;">Status</th><th style="width:180px;">Position</th><th style="width:120px;">Minutes</th></tr></thead>\
                                    <tbody id="fixtureSquadEditorBody"></tbody>\
                                </table>\
                            </div>\
                            <div class="d-flex justify-content-end gap-2 mt-4">\
                                <button type="button" class="btn btn-outline-secondary" id="cancelSquadInlineBtn">Cancel</button>\
                                <button type="submit" class="btn btn-primary">Save Matchday Squad</button>\
                            </div>\
                        </form>\
                    </div>\
                </div>'
            : '';
        const recordEditorSection = detail.canEditMatchRecord
            ? '<div class="col-12 d-none" id="fixtureRecordEditorSection">\
                    <div class="fixture-detail-card p-4">\
                        <div class="d-flex justify-content-between align-items-center gap-3 flex-wrap mb-3">\
                            <div>\
                                <h5 class="fixture-section-title">Update Match Record</h5>\
                                <div class="fixture-section-subtitle">Record the official result, conditions, and half-by-half summary for this match.</div>\
                            </div>\
                        </div>\
                        <form id="fixtureRecordInlineForm">\
                            <input type="hidden" id="fixtureRecordId">\
                            <div class="row g-3">\
                                <div class="col-md-3"><label class="form-label">Status</label><select id="fixtureRecordStatus" class="form-select"><option value="SCHEDULED">Scheduled</option><option value="COMPLETED">Completed</option><option value="CANCELLED">Cancelled</option></select></div>\
                                <div class="col-md-3"><label class="form-label">Our Score</label><input type="number" min="0" id="fixtureRecordOurScore" class="form-control"></div>\
                                <div class="col-md-3"><label class="form-label">Opponent Score</label><input type="number" min="0" id="fixtureRecordOpponentScore" class="form-control"></div>\
                                <div class="col-md-3"><label class="form-label">Result</label><select id="fixtureRecordResult" class="form-select"><option value="">Auto from score</option><option value="WON">Won</option><option value="LOST">Lost</option><option value="DREW">Drew</option></select></div>\
                                <div class="col-md-3"><label class="form-label">Competition</label><input type="text" id="fixtureRecordCompetition" class="form-control" placeholder="League / Cup"></div>\
                                <div class="col-md-4"><label class="form-label">Referee</label><input type="text" id="fixtureRecordReferee" class="form-control" placeholder="Referee name"></div>\
                                <div class="col-md-4"><label class="form-label">Weather</label><input type="text" id="fixtureRecordWeather" class="form-control" placeholder="e.g. Dry, windy"></div>\
                                <div class="col-md-4"><label class="form-label">Match Summary</label><input type="text" id="fixtureRecordSummary" class="form-control" placeholder="Short headline for this match"></div>\
                                <div class="col-md-3"><label class="form-label">First Half Our Score</label><input type="number" min="0" id="fixtureRecordFirstHalfOurScore" class="form-control"></div>\
                                <div class="col-md-3"><label class="form-label">First Half Opponent Score</label><input type="number" min="0" id="fixtureRecordFirstHalfOpponentScore" class="form-control"></div>\
                                <div class="col-md-6"><label class="form-label">First Half Comments</label><input type="text" id="fixtureRecordFirstHalfComments" class="form-control" placeholder="Summary of the first half"></div>\
                                <div class="col-md-3"><label class="form-label">Second Half Our Score</label><input type="number" min="0" id="fixtureRecordSecondHalfOurScore" class="form-control"></div>\
                                <div class="col-md-3"><label class="form-label">Second Half Opponent Score</label><input type="number" min="0" id="fixtureRecordSecondHalfOpponentScore" class="form-control"></div>\
                                <div class="col-md-6"><label class="form-label">Second Half Comments</label><input type="text" id="fixtureRecordSecondHalfComments" class="form-control" placeholder="Summary of the second half"></div>\
                                <div class="col-12"><label class="form-label">Match Notes</label><textarea id="fixtureRecordNotes" class="form-control" rows="4"></textarea></div>\
                            </div>\
                            <div class="d-flex justify-content-end gap-2 mt-4">\
                                <button type="button" class="btn btn-outline-secondary" id="cancelMatchRecordInlineBtn">Cancel</button>\
                                <button type="submit" class="btn btn-primary">Save Match Record</button>\
                            </div>\
                        </form>\
                    </div>\
                </div>'
            : '';

        els.fixtureDetailBody.innerHTML = '\
            <div class="row g-4">\
                <div class="col-12">\
                    <div class="fixture-detail-card p-4">\
                        <div class="d-flex justify-content-between align-items-start gap-3 flex-wrap">\
                            <div>\
                                <div class="fixture-meta-label mb-2">Match Summary</div>\
                                <h3 class="fixture-section-title">' + escapeHtml(detail.teamName || '') + ' vs ' + escapeHtml(detail.opponent || '') + '</h3>\
                                <div class="fixture-section-subtitle">' + escapeHtml(detail.teamAgeGroup || '') + '</div>\
                                <div class="mt-3">\
                                    <div class="fixture-meta-label">Final Score</div>\
                                    <div class="fixture-meta-value" style="font-size:2.2rem;">' + escapeHtml(formatScore(detail)) + '</div>\
                                    <div class="text-muted small mt-1">Overall result: ' + escapeHtml(formatResultLabel(detail.result)) + '</div>\
                                </div>\
                            </div>\
                            <span class="fixture-pill ' + statusToClass(detail.status) + '">' + escapeHtml(formatStatusLabel(detail.status)) + '</span>\
                        </div>\
                    </div>\
                </div>\
                <div class="col-12">\
                    <div class="fixture-meta-grid">\
                        <div class="fixture-meta-item"><div class="fixture-meta-label">Match Date</div><div class="fixture-meta-value">' + escapeHtml(detail.matchDate || '-') + '</div></div>\
                        <div class="fixture-meta-item"><div class="fixture-meta-label">Venue</div><div class="fixture-meta-value">' + escapeHtml(detail.venue || '-') + '</div></div>\
                        <div class="fixture-meta-item"><div class="fixture-meta-label">Home / Away</div><div class="fixture-meta-value">' + escapeHtml(formatHomeAway(detail.homeAway)) + '</div></div>\
                        <div class="fixture-meta-item"><div class="fixture-meta-label">Scoreline</div><div class="fixture-meta-value">' + escapeHtml(formatScore(detail)) + '</div></div>\
                    </div>\
                </div>\
                ' + scheduleEditorSection + '\
                ' + squadManagementSection + '\
                <div class="col-12">\
                    <div class="fixture-detail-card p-4">\
                        <div class="d-flex justify-content-between align-items-center gap-3 flex-wrap mb-3">\
                            <div>\
                                <h5 class="fixture-section-title">Match Record</h5>\
                                <div class="fixture-section-subtitle">Result, officials, and the coaching summary for this fixture.</div>\
                            </div>\
                        </div>\
                        <div class="fixture-meta-grid">\
                            <div class="fixture-meta-item"><div class="fixture-meta-label">Competition</div><div class="fixture-meta-value">' + escapeHtml(detail.competition || '-') + '</div></div>\
                            <div class="fixture-meta-item"><div class="fixture-meta-label">Referee</div><div class="fixture-meta-value">' + escapeHtml(detail.referee || '-') + '</div></div>\
                            <div class="fixture-meta-item"><div class="fixture-meta-label">Weather</div><div class="fixture-meta-value">' + escapeHtml(detail.weather || '-') + '</div></div>\
                            <div class="fixture-meta-item"><div class="fixture-meta-label">Summary</div><div class="fixture-meta-value">' + escapeHtml(detail.summary || '-') + '</div></div>\
                        </div>\
                        <div class="fixture-meta-label mt-4 mb-2">Match Notes</div>\
                        <div class="text-muted">' + escapeHtml(detail.notes || 'No notes provided.') + '</div>\
                        <div class="row g-3 mt-1">\
                            <div class="col-lg-4">\
                                <div class="fixture-meta-item h-100">\
                                    <div class="fixture-meta-label">Match Result</div>\
                                    <div class="fixture-meta-value">' + escapeHtml(formatResultLabel(detail.result)) + '</div>\
                                </div>\
                            </div>\
                            <div class="col-lg-4">\
                                <div class="fixture-meta-item h-100">\
                                    <div class="fixture-meta-label">First Half Score</div>\
                                    <div class="fixture-meta-value">' + escapeHtml(formatHalfScore(detail.firstHalfOurScore, detail.firstHalfOpponentScore)) + '</div>\
                                    <div class="text-muted mt-2 small">' + escapeHtml(detail.firstHalfComments || 'No first-half comments.') + '</div>\
                                </div>\
                            </div>\
                            <div class="col-lg-4">\
                                <div class="fixture-meta-item h-100">\
                                    <div class="fixture-meta-label">Second Half Score</div>\
                                    <div class="fixture-meta-value">' + escapeHtml(formatHalfScore(detail.secondHalfOurScore, detail.secondHalfOpponentScore)) + '</div>\
                                    <div class="text-muted mt-2 small">' + escapeHtml(detail.secondHalfComments || 'No second-half comments.') + '</div>\
                                </div>\
                            </div>\
                        </div>\
                    </div>\
                </div>\
                <div class="col-12">\
                    <div class="fixture-detail-card p-4">\
                        <div class="d-flex justify-content-between align-items-center gap-3 flex-wrap mb-3">\
                            <div>\
                                <h5 class="fixture-section-title">Squad List</h5>\
                                <div class="fixture-section-subtitle">' + (showPerformanceActions
                                    ? 'Review participating players and open their individual match record pages.'
                                    : 'Review the participating players selected for this fixture.') + '</div>\
                            </div>\
                        </div>\
                        <div class="table-responsive">\
                            <table class="table squad-table align-middle mb-0">\
                                <thead><tr><th>Player</th><th>Position</th><th>Squad Role</th><th>Played</th><th>Minutes</th>' + actionHeader + '</tr></thead>\
                                <tbody>' + (squadRows || '<tr><td colspan="' + (showPerformanceActions ? '6' : '5') + '" class="text-center text-muted py-4">No players are currently linked to this team.</td></tr>') + '</tbody>\
                            </table>\
                        </div>\
                    </div>\
                </div>\
                ' + recordEditorSection + '\
            </div>';
    }

    async function loadFixtureTeamOptions() {
        const res = await apiRequest('/fixture/options/teams');
        fixtureTeamOptions = Array.isArray(res.data) ? res.data : [];
    }

    async function loadFixturePlayerOptions(teamId) {
        if (!teamId) {
            fixturePlayerOptions = [];
            return;
        }
        const res = await apiRequest('/fixture/options/players?teamId=' + encodeURIComponent(teamId));
        fixturePlayerOptions = Array.isArray(res.data) ? res.data : [];
    }

    function openScheduleEditSection() {
        if (!fixtureDetail || !fixtureDetail.canEditFixture) {
            return;
        }
        if (!fixtureTeamOptions.length) {
            showFeedbackModal('Fixture Error', 'Unable to load available teams right now.');
            return;
        }
        const section = document.getElementById('fixtureScheduleEditorSection');
        const idInput = document.getElementById('fixtureDetailId');
        const teamSelect = document.getElementById('fixtureDetailTeamId');
        const opponentInput = document.getElementById('fixtureDetailOpponent');
        const dateInput = document.getElementById('fixtureDetailMatchDate');
        const venueInput = document.getElementById('fixtureDetailVenue');
        const homeAwaySelect = document.getElementById('fixtureDetailHomeAway');
        if (!section || !idInput || !teamSelect || !opponentInput || !dateInput || !venueInput || !homeAwaySelect) {
            return;
        }
        idInput.value = fixtureDetail.id || '';
        opponentInput.value = fixtureDetail.opponent || '';
        dateInput.value = toDateTimeLocalValue(fixtureDetail.matchDate || '');
        venueInput.value = fixtureDetail.venue || '';
        homeAwaySelect.value = fixtureDetail.homeAway || 'HOME';
        teamSelect.innerHTML = fixtureTeamOptions.map(function (team) {
            return '<option value="' + escapeHtml(team.id || '') + '">' + escapeHtml(team.name || '') + ' (' + escapeHtml(team.ageGroup || '') + ')</option>';
        }).join('');
        teamSelect.value = String(fixtureDetail.teamId || '');
        section.classList.remove('d-none');
        section.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }

    function closeScheduleEditSection() {
        const section = document.getElementById('fixtureScheduleEditorSection');
        if (!section) {
            return;
        }
        section.classList.add('d-none');
    }

    function openSquadManagementSection() {
        if (!fixtureDetail || !fixtureDetail.canManageSquad) {
            return;
        }
        if (!fixturePlayerOptions.length) {
            showFeedbackModal('Squad Error', 'Unable to load available players right now.');
            return;
        }
        const section = document.getElementById('fixtureSquadEditorSection');
        const body = document.getElementById('fixtureSquadEditorBody');
        if (!section || !body) {
            return;
        }
        const selectedMap = new Map((fixtureDetail.squadPlayers || []).map(function (player) {
            return [String(player.playerId), player];
        }));
        body.innerHTML = fixturePlayerOptions.map(function (player) {
            const selected = selectedMap.get(String(player.playerId));
            const squadStatus = selected && selected.squadStatus ? selected.squadStatus : 'DID_NOT_PLAY';
            const minutes = selected && selected.minutesPlayed != null ? selected.minutesPlayed : 0;
            const position = selected && selected.position ? selected.position : (player.position || '');
            return '<tr>\
                <td><div class="form-check"><input class="form-check-input fixture-squad-select" type="checkbox" data-player-id="' + escapeHtml(player.playerId || '') + '" id="fixtureSquadSelect' + escapeHtml(player.playerId || '') + '"' + (selected ? ' checked' : '') + '><label class="form-check-label" for="fixtureSquadSelect' + escapeHtml(player.playerId || '') + '"><span class="fw-semibold">' + escapeHtml(player.nickName || '') + '</span><span class="text-muted ms-2 small">' + escapeHtml(player.memberCategory || '') + '</span></label></div></td>\
                <td><select class="form-select fixture-squad-status" data-player-id="' + escapeHtml(player.playerId || '') + '"><option value="STARTER"' + (squadStatus === 'STARTER' ? ' selected' : '') + '>Starter</option><option value="BENCH"' + (squadStatus === 'BENCH' ? ' selected' : '') + '>Bench</option><option value="DID_NOT_PLAY"' + (squadStatus === 'DID_NOT_PLAY' ? ' selected' : '') + '>Did Not Play</option></select></td>\
                <td><select class="form-select fixture-squad-position" data-player-id="' + escapeHtml(player.playerId || '') + '">' + buildPositionOptions(position) + '</select></td>\
                <td><input type="number" min="0" class="form-control fixture-squad-minutes" data-player-id="' + escapeHtml(player.playerId || '') + '" value="' + escapeHtml(minutes) + '"></td>\
            </tr>';
        }).join('');
        section.classList.remove('d-none');
        section.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }

    function closeSquadManagementSection() {
        const section = document.getElementById('fixtureSquadEditorSection');
        if (!section) {
            return;
        }
        section.classList.add('d-none');
    }

    function openRecordEditSection() {
        if (!fixtureDetail || !fixtureDetail.canEditMatchRecord) {
            return;
        }
        const section = document.getElementById('fixtureRecordEditorSection');
        if (!section) {
            return;
        }
        document.getElementById('fixtureRecordId').value = fixtureDetail.id || '';
        document.getElementById('fixtureRecordStatus').value = fixtureDetail.status || 'SCHEDULED';
        document.getElementById('fixtureRecordOurScore').value = fixtureDetail.ourScore != null ? fixtureDetail.ourScore : '';
        document.getElementById('fixtureRecordOpponentScore').value = fixtureDetail.opponentScore != null ? fixtureDetail.opponentScore : '';
        document.getElementById('fixtureRecordResult').value = fixtureDetail.result || '';
        document.getElementById('fixtureRecordCompetition').value = fixtureDetail.competition || '';
        document.getElementById('fixtureRecordReferee').value = fixtureDetail.referee || '';
        document.getElementById('fixtureRecordWeather').value = fixtureDetail.weather || '';
        document.getElementById('fixtureRecordSummary').value = fixtureDetail.summary || '';
        document.getElementById('fixtureRecordFirstHalfOurScore').value = fixtureDetail.firstHalfOurScore != null ? fixtureDetail.firstHalfOurScore : '';
        document.getElementById('fixtureRecordFirstHalfOpponentScore').value = fixtureDetail.firstHalfOpponentScore != null ? fixtureDetail.firstHalfOpponentScore : '';
        document.getElementById('fixtureRecordFirstHalfComments').value = fixtureDetail.firstHalfComments || '';
        document.getElementById('fixtureRecordSecondHalfOurScore').value = fixtureDetail.secondHalfOurScore != null ? fixtureDetail.secondHalfOurScore : '';
        document.getElementById('fixtureRecordSecondHalfOpponentScore').value = fixtureDetail.secondHalfOpponentScore != null ? fixtureDetail.secondHalfOpponentScore : '';
        document.getElementById('fixtureRecordSecondHalfComments').value = fixtureDetail.secondHalfComments || '';
        document.getElementById('fixtureRecordNotes').value = fixtureDetail.notes || '';
        section.classList.remove('d-none');
        section.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }

    function closeRecordEditSection() {
        const section = document.getElementById('fixtureRecordEditorSection');
        if (!section) {
            return;
        }
        section.classList.add('d-none');
    }

    async function saveFixture() {
        try {
            const res = await apiRequest('/fixture/save', {
                method: 'POST',
                headers: Object.assign({ 'Content-Type': 'application/json' }, getAuthHeaders()),
                body: JSON.stringify({
                    id: document.getElementById('fixtureDetailId').value || null,
                    teamId: document.getElementById('fixtureDetailTeamId').value || null,
                    opponent: document.getElementById('fixtureDetailOpponent').value.trim(),
                    matchDate: document.getElementById('fixtureDetailMatchDate').value || null,
                    venue: document.getElementById('fixtureDetailVenue').value.trim(),
                    homeAway: document.getElementById('fixtureDetailHomeAway').value
                })
            });
            if (res.code === 200) {
                closeScheduleEditSection();
                showFeedbackModal('Fixture Saved', 'Fixture information has been updated successfully.');
                await loadFixture();
                return;
            }
            showFeedbackModal('Fixture Error', res.msg || 'Unable to save this fixture right now.');
        } catch (error) {
            showFeedbackModal('Fixture Error', error.message || 'Unable to save this fixture right now.');
        }
    }

    async function saveMatchRecord() {
        try {
            const res = await apiRequest('/fixture/record/save', {
                method: 'POST',
                headers: Object.assign({ 'Content-Type': 'application/json' }, getAuthHeaders()),
                body: JSON.stringify({
                    id: document.getElementById('fixtureRecordId').value || null,
                    status: document.getElementById('fixtureRecordStatus').value,
                    ourScore: normalizeNullableNumber(document.getElementById('fixtureRecordOurScore').value),
                    opponentScore: normalizeNullableNumber(document.getElementById('fixtureRecordOpponentScore').value),
                    result: document.getElementById('fixtureRecordResult').value || null,
                    competition: document.getElementById('fixtureRecordCompetition').value.trim(),
                    referee: document.getElementById('fixtureRecordReferee').value.trim(),
                    weather: document.getElementById('fixtureRecordWeather').value.trim(),
                    summary: document.getElementById('fixtureRecordSummary').value.trim(),
                    firstHalfOurScore: normalizeNullableNumber(document.getElementById('fixtureRecordFirstHalfOurScore').value),
                    firstHalfOpponentScore: normalizeNullableNumber(document.getElementById('fixtureRecordFirstHalfOpponentScore').value),
                    firstHalfComments: document.getElementById('fixtureRecordFirstHalfComments').value.trim(),
                    secondHalfOurScore: normalizeNullableNumber(document.getElementById('fixtureRecordSecondHalfOurScore').value),
                    secondHalfOpponentScore: normalizeNullableNumber(document.getElementById('fixtureRecordSecondHalfOpponentScore').value),
                    secondHalfComments: document.getElementById('fixtureRecordSecondHalfComments').value.trim(),
                    notes: document.getElementById('fixtureRecordNotes').value.trim()
                })
            });
            if (res.code === 200) {
                closeRecordEditSection();
                showFeedbackModal('Match Record Saved', 'Official match result and half-by-half details have been updated successfully.');
                await loadFixture();
                return;
            }
            showFeedbackModal('Match Record Error', res.msg || 'Unable to save this match record right now.');
        } catch (error) {
            showFeedbackModal('Match Record Error', error.message || 'Unable to save this match record right now.');
        }
    }

    async function saveFixtureSquad() {
        try {
            const selectedMembers = Array.from(document.querySelectorAll('.fixture-squad-select:checked')).map(function (checkbox) {
                const playerId = checkbox.getAttribute('data-player-id');
                const status = document.querySelector('.fixture-squad-status[data-player-id="' + playerId + '"]');
                const position = document.querySelector('.fixture-squad-position[data-player-id="' + playerId + '"]');
                const minutes = document.querySelector('.fixture-squad-minutes[data-player-id="' + playerId + '"]');
                return {
                    playerId: playerId,
                    squadStatus: status ? status.value : 'DID_NOT_PLAY',
                    position: position ? position.value : '',
                    minutesPlayed: normalizeNullableNumber(minutes ? minutes.value : '')
                };
            });
            if (!selectedMembers.length) {
                showFeedbackModal('Squad Error', 'Select at least one player for this matchday squad.');
                return;
            }
            const res = await apiRequest('/fixture/squad/save', {
                method: 'POST',
                headers: Object.assign({ 'Content-Type': 'application/json' }, getAuthHeaders()),
                body: JSON.stringify({
                    fixtureId: fixtureDetail.id,
                    members: selectedMembers
                })
            });
            if (res.code === 200) {
                closeSquadManagementSection();
                showFeedbackModal('Squad Saved', 'Matchday squad has been updated successfully.');
                await loadFixture();
                return;
            }
            showFeedbackModal('Squad Error', res.msg || 'Unable to save this matchday squad right now.');
        } catch (error) {
            showFeedbackModal('Squad Error', error.message || 'Unable to save this matchday squad right now.');
        }
    }

    function normalizeNullableNumber(value) {
        if (value === '' || value == null) {
            return null;
        }
        const parsed = Number(value);
        return Number.isNaN(parsed) ? null : Math.max(parsed, 0);
    }

    function toDateTimeLocalValue(value) {
        return value ? String(value).replace(' ', 'T') : '';
    }

    function statusToClass(status) {
        const normalized = String(status || '').toUpperCase();
        if (normalized === 'COMPLETED') {
            return 'completed';
        }
        if (normalized === 'CANCELLED') {
            return 'cancelled';
        }
        return 'scheduled';
    }

    function formatStatusLabel(status) {
        const normalized = String(status || '').toUpperCase();
        if (normalized === 'COMPLETED') {
            return 'Completed';
        }
        if (normalized === 'CANCELLED') {
            return 'Cancelled';
        }
        return 'Scheduled';
    }

    function formatResultLabel(result) {
        const normalized = String(result || '').toUpperCase();
        if (normalized === 'WON') {
            return 'Won';
        }
        if (normalized === 'LOST') {
            return 'Lost';
        }
        if (normalized === 'DREW') {
            return 'Drew';
        }
        return 'TBC';
    }

    function formatHalfScore(ourScore, opponentScore) {
        if (ourScore == null && opponentScore == null) {
            return 'TBC';
        }
        return (ourScore == null ? 0 : ourScore) + ' - ' + (opponentScore == null ? 0 : opponentScore);
    }

    function formatHomeAway(value) {
        return String(value || '').toUpperCase() === 'AWAY' ? 'Away' : 'Home';
    }

    function formatSquadStatusLabel(value) {
        const normalized = String(value || '').toUpperCase();
        if (normalized === 'STARTER') {
            return 'Starter';
        }
        if (normalized === 'DID_NOT_PLAY') {
            return 'Did Not Play';
        }
        return 'Bench';
    }

    function buildPositionOptions(selectedPosition) {
        const options = ['', 'Full back', 'Wing', 'Centre', 'Fly half', 'Scrum half', 'Hooker', 'Prop', '2nd row', 'Back row'];
        return options.map(function (value) {
            const label = value || 'Select position';
            return '<option value="' + escapeHtml(value) + '"' + (value === selectedPosition ? ' selected' : '') + '>' + escapeHtml(label) + '</option>';
        }).join('');
    }

    function formatScore(detail) {
        if (detail.ourScore == null && detail.opponentScore == null) {
            return 'TBC';
        }
        const our = detail.ourScore == null ? 0 : detail.ourScore;
        const opp = detail.opponentScore == null ? 0 : detail.opponentScore;
        return our + ' - ' + opp;
    }
})();
