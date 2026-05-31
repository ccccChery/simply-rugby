(function () {
    if (window.AppChrome && typeof window.AppChrome.init === 'function') {
        window.AppChrome.init();
    }

    const API_ROOT = window.API_BASE || 'http://localhost:8000';
    const token = localStorage.getItem('token');
    const trainingId = getEmbeddedParam('trainingId');
    const openEdit = getEmbeddedParam('edit') === '1';
    let trainingDetail = null;
    let trainingPlayerOptions = [];

    const els = {
        backToTrainingListBtn: document.getElementById('backToTrainingListBtn'),
        editTrainingBtn: document.getElementById('editTrainingBtn'),
        manageAttendanceBtn: document.getElementById('manageAttendanceBtn'),
        trainingDetailTitle: document.getElementById('trainingDetailTitle'),
        trainingDetailSubtitle: document.getElementById('trainingDetailSubtitle'),
        trainingDetailBody: document.getElementById('trainingDetailBody'),
        feedbackModal: document.getElementById('trainingDetailFeedbackModal'),
        feedbackTitle: document.getElementById('trainingDetailFeedbackTitle'),
        feedbackBody: document.getElementById('trainingDetailFeedbackBody')
    };

    bindEvents();
    loadTraining();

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

    function openModal(modalEl) {
        if (!modalEl) return;
        modalEl.classList.add('show');
        modalEl.style.display = 'block';
        document.body.style.overflow = 'hidden';
    }

    function closeModal(modalEl) {
        if (!modalEl) return;
        modalEl.classList.remove('show');
        modalEl.style.display = 'none';
        if (!document.querySelector('.modal.show')) {
            document.body.style.overflow = '';
        }
    }

    function showFeedbackModal(title, message) {
        els.feedbackTitle.textContent = title || 'Training Notice';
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
        els.backToTrainingListBtn.addEventListener('click', function () {
            window.location.href = rootRelative('pages/training-list.html');
        });

        els.editTrainingBtn.addEventListener('click', openTrainingEditSection);
        els.manageAttendanceBtn.addEventListener('click', openAttendanceSection);

        document.addEventListener('click', function (event) {
            if (event.target.closest('#cancelTrainingInlineBtn')) {
                closeTrainingEditSection();
                return;
            }
            if (event.target.closest('#cancelAttendanceInlineBtn')) {
                closeAttendanceSection();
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

        document.addEventListener('submit', function (event) {
            if (event.target && event.target.id === 'trainingInlineForm') {
                event.preventDefault();
                saveTraining();
                return;
            }
            if (event.target && event.target.id === 'trainingAttendanceInlineForm') {
                event.preventDefault();
                saveAttendance();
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

    async function loadTraining() {
        if (!trainingId) {
            els.trainingDetailBody.innerHTML = '<div class="alert alert-danger mb-0">Training id is missing.</div>';
            return;
        }
        try {
            const res = await apiRequest('/training/' + trainingId);
            if (res.code !== 200 || !res.data) {
                els.trainingDetailBody.innerHTML = '<div class="alert alert-danger mb-0">' + escapeHtml(res.msg || 'Unable to load this training.') + '</div>';
                return;
            }
            trainingDetail = res.data;
            renderTrainingDetail(trainingDetail);
            els.editTrainingBtn.classList.toggle('d-none', !trainingDetail.canEditTraining);
            els.manageAttendanceBtn.classList.toggle('d-none', !trainingDetail.canManageAttendance);
            if (trainingDetail.canEditTraining) {
                await loadTrainingPlayerOptions(trainingDetail.teamId, trainingDetail.participants || [], trainingDetail.id);
            }
            if (openEdit) {
                if (trainingDetail.canEditTraining) {
                    openTrainingEditSection();
                } else if (trainingDetail.canManageAttendance) {
                    openAttendanceSection();
                }
            }
        } catch (error) {
            els.trainingDetailBody.innerHTML = '<div class="alert alert-danger mb-0">' + escapeHtml(error.message || 'Unable to load this training right now.') + '</div>';
        }
    }

    function renderTrainingDetail(detail) {
        els.trainingDetailTitle.textContent = detail.title || 'Training Detail';
        els.trainingDetailSubtitle.textContent = 'Review the training summary, selected players, attendance records, and the coach responsible for this session.';
        const participantRows = (detail.participants || []).map(function (player) {
            return '<tr><td><div class="fw-bold">' + escapeHtml(player.nickName || '') + '</div><div class="text-muted small">' + escapeHtml(player.memberCategory || '') + '</div></td><td>' + escapeHtml(player.position || '-') + '</td><td>' + escapeHtml(formatAttendanceStatus(player.attendanceStatus)) + '</td><td>' + escapeHtml(player.attendanceMinutes == null ? 0 : player.attendanceMinutes) + '</td><td>' + escapeHtml(player.remarks || '-') + '</td></tr>';
        }).join('');

        const trainingEditorSection = detail.canEditTraining
            ? '<div class="col-12 d-none" id="trainingEditorSection">\
                    <div class="training-detail-card p-4">\
                        <div class="d-flex justify-content-between align-items-center gap-3 flex-wrap mb-3">\
                            <div><h5 class="training-section-title">Update Training</h5><div class="training-section-subtitle">Adjust the session details and selected players for this training.</div></div>\
                        </div>\
                        <form id="trainingInlineForm">\
                            <input type="hidden" id="trainingInlineId">\
                            <div class="row g-3">\
                                <div class="col-md-6"><label class="form-label">Title</label><input type="text" id="trainingInlineTitle" class="form-control" required></div>\
                                <div class="col-md-6"><label class="form-label">Start Time</label><input type="datetime-local" id="trainingInlineDate" class="form-control" required></div>\
                                <div class="col-md-6"><label class="form-label">End Time</label><input type="datetime-local" id="trainingInlineEndTime" class="form-control" required></div>\
                                <div class="col-md-6"><label class="form-label">Venue</label><input type="text" id="trainingInlineVenue" class="form-control" required></div>\
                                <div class="col-md-6"><label class="form-label">Status</label><select id="trainingInlineStatus" class="form-select"><option value="SCHEDULED">Scheduled</option><option value="COMPLETED">Completed</option><option value="CANCELLED">Cancelled</option></select></div>\
                                <div class="col-md-12"><label class="form-label">Focus</label><input type="text" id="trainingInlineFocus" class="form-control"></div>\
                                <div class="col-12"><label class="form-label">Activities Undertaken</label><textarea id="trainingInlineActivities" class="form-control" rows="4" placeholder="Outline the drills, skills, and activities completed in this session."></textarea></div>\
                                <div class="col-12"><label class="form-label">Accidents / Injuries</label><textarea id="trainingInlineAccidents" class="form-control" rows="3" placeholder="Record any accidents, injuries, or note that none were reported."></textarea></div>\
                                <div class="col-12"><label class="form-label">Notes</label><textarea id="trainingInlineNotes" class="form-control" rows="4"></textarea></div>\
                                <div class="col-12">\
                                    <div class="d-flex justify-content-between align-items-center mb-2">\
                                        <label class="form-label mb-0">Selected Players</label>\
                                        <div class="form-check mb-0"><input class="form-check-input" type="checkbox" id="trainingInlineSelectAll"><label class="form-check-label" for="trainingInlineSelectAll">Select Entire Team</label></div>\
                                    </div>\
                                    <div class="border rounded-4 bg-light-subtle" id="trainingInlinePlayerList"></div>\
                                </div>\
                            </div>\
                            <div class="d-flex justify-content-end gap-2 mt-4">\
                                <button type="button" class="btn btn-outline-secondary" id="cancelTrainingInlineBtn">Cancel</button>\
                                <button type="submit" class="btn btn-primary">Save Training</button>\
                            </div>\
                        </form>\
                    </div>\
                </div>'
            : '';

        const attendanceSection = detail.canManageAttendance
            ? '<div class="col-12 d-none" id="trainingAttendanceEditorSection">\
                    <div class="training-detail-card p-4">\
                        <div class="d-flex justify-content-between align-items-center gap-3 flex-wrap mb-3">\
                            <div><h5 class="training-section-title">Update Attendance</h5><div class="training-section-subtitle">Confirm who attended this session and add remarks where needed.</div></div>\
                        </div>\
                        <form id="trainingAttendanceInlineForm">\
                            <div class="table-responsive">\
                                <table class="table participant-table align-middle mb-0">\
                                    <thead><tr><th>Player</th><th>Status</th><th>Minutes Attended</th><th>Remarks</th></tr></thead>\
                                    <tbody id="trainingAttendanceEditorBody"></tbody>\
                                </table>\
                            </div>\
                            <div class="d-flex justify-content-end gap-2 mt-4">\
                                <button type="button" class="btn btn-outline-secondary" id="cancelAttendanceInlineBtn">Cancel</button>\
                                <button type="submit" class="btn btn-primary">Save Attendance</button>\
                            </div>\
                        </form>\
                    </div>\
                </div>'
            : '';

        els.trainingDetailBody.innerHTML = '\
            <div class="row g-4">\
                <div class="col-12">\
                    <div class="training-detail-card p-4">\
                        <div class="d-flex justify-content-between align-items-start gap-3 flex-wrap">\
                            <div>\
                                <div class="training-meta-label mb-2">Training Summary</div>\
                                <h3 class="training-section-title">' + escapeHtml(detail.title || '') + '</h3>\
                                <div class="training-section-subtitle">' + escapeHtml(detail.teamName || '') + (detail.teamAgeGroup ? ' | ' + escapeHtml(detail.teamAgeGroup) : '') + '</div>\
                            </div>\
                            <span class="training-pill ' + statusToClass(detail.status) + '">' + escapeHtml(formatStatusLabel(detail.status)) + '</span>\
                        </div>\
                    </div>\
                </div>\
                <div class="col-12">\
                    <div class="training-meta-grid">\
                        <div class="training-meta-item"><div class="training-meta-label">Start Time</div><div class="training-meta-value">' + escapeHtml(detail.trainingDate || '-') + '</div></div>\
                        <div class="training-meta-item"><div class="training-meta-label">End Time</div><div class="training-meta-value">' + escapeHtml(detail.endTime || '-') + '</div></div>\
                        <div class="training-meta-item"><div class="training-meta-label">Venue</div><div class="training-meta-value">' + escapeHtml(detail.venue || '-') + '</div></div>\
                        <div class="training-meta-item"><div class="training-meta-label">Focus</div><div class="training-meta-value">' + escapeHtml(detail.focus || '-') + '</div></div>\
                        <div class="training-meta-item"><div class="training-meta-label">Participants</div><div class="training-meta-value">' + escapeHtml((detail.participants || []).length) + '</div></div>\
                        <div class="training-meta-item"><div class="training-meta-label">Arranged By</div><div class="training-meta-value">' + escapeHtml(detail.coachName || 'Assigned coach') + '</div></div>\
                    </div>\
                </div>\
                ' + trainingEditorSection + '\
                <div class="col-12">\
                    <div class="training-detail-card p-4">\
                        <h5 class="training-section-title mb-2">Session Record</h5>\
                        <div class="row g-3">\
                            <div class="col-lg-6">\
                                <div class="training-meta-label mb-2">Activities Undertaken</div>\
                                <div class="text-muted">' + escapeHtml(detail.activities || 'No training activities have been recorded yet.') + '</div>\
                            </div>\
                            <div class="col-lg-6">\
                                <div class="training-meta-label mb-2">Accidents / Injuries</div>\
                                <div class="text-muted">' + escapeHtml(detail.accidentsInjuries || 'No accidents or injuries have been recorded for this session.') + '</div>\
                            </div>\
                        </div>\
                    </div>\
                </div>\
                <div class="col-12">\
                    <div class="training-detail-card p-4">\
                        <h5 class="training-section-title mb-2">Training Notes</h5>\
                        <div class="text-muted">' + escapeHtml(detail.notes || 'No notes provided yet.') + '</div>\
                    </div>\
                </div>\
                <div class="col-12">\
                    <div class="training-detail-card p-4">\
                        <div class="d-flex justify-content-between align-items-center gap-3 flex-wrap mb-3">\
                            <div><h5 class="training-section-title">Selected Players</h5><div class="training-section-subtitle">This session is arranged per player, so only the selected roster appears here.</div></div>\
                        </div>\
                        <div class="table-responsive">\
                            <table class="table participant-table align-middle mb-0">\
                                <thead><tr><th>Player</th><th>Position</th><th>Attendance</th><th>Minutes</th><th>Remarks</th></tr></thead>\
                                <tbody>' + (participantRows || '<tr><td colspan="5" class="text-center text-muted py-4">No players have been selected for this training yet.</td></tr>') + '</tbody>\
                            </table>\
                        </div>\
                    </div>\
                </div>\
                ' + attendanceSection + '\
            </div>';
    }

    async function loadTrainingPlayerOptions(teamId, fallbackParticipants, trainingId) {
        if (!teamId) {
            trainingPlayerOptions = [];
            return;
        }
        const suffix = trainingId ? '&trainingId=' + encodeURIComponent(trainingId) : '';
        const res = await apiRequest('/training/options/players?teamId=' + encodeURIComponent(teamId) + suffix);
        trainingPlayerOptions = Array.isArray(res.data) ? res.data : [];
        if (!trainingPlayerOptions.length && Array.isArray(fallbackParticipants) && fallbackParticipants.length) {
            trainingPlayerOptions = fallbackParticipants.map(function (player) {
                return {
                    playerId: player.playerId,
                    userId: player.userId,
                    nickName: player.nickName,
                    memberCategory: player.memberCategory,
                    position: player.position
                };
            });
        }
    }

    async function openTrainingEditSection() {
        if (!trainingDetail || !trainingDetail.canEditTraining) return;
        await loadTrainingPlayerOptions(trainingDetail.teamId, trainingDetail.participants || [], trainingDetail.id);
        const section = document.getElementById('trainingEditorSection');
        if (!section) return;
        document.getElementById('trainingInlineId').value = trainingDetail.id || '';
        document.getElementById('trainingInlineTitle').value = trainingDetail.title || '';
        document.getElementById('trainingInlineDate').value = toDateTimeLocalValue(trainingDetail.trainingDate || '');
        document.getElementById('trainingInlineEndTime').value = toDateTimeLocalValue(trainingDetail.endTime || '');
        document.getElementById('trainingInlineVenue').value = trainingDetail.venue || '';
        document.getElementById('trainingInlineStatus').value = trainingDetail.status || 'SCHEDULED';
        document.getElementById('trainingInlineFocus').value = trainingDetail.focus || '';
        document.getElementById('trainingInlineActivities').value = trainingDetail.activities || '';
        document.getElementById('trainingInlineAccidents').value = trainingDetail.accidentsInjuries || '';
        document.getElementById('trainingInlineNotes').value = trainingDetail.notes || '';
        renderTrainingInlinePlayers((trainingDetail.participants || []).map(function (item) { return item.playerId; }));
        section.classList.remove('d-none');
        section.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }

    function closeTrainingEditSection() {
        const section = document.getElementById('trainingEditorSection');
        if (section) section.classList.add('d-none');
    }

    function renderTrainingInlinePlayers(selectedPlayerIds) {
        const selectedSet = new Set((selectedPlayerIds || []).map(String));
        const container = document.getElementById('trainingInlinePlayerList');
        if (!container) return;
        container.innerHTML = trainingPlayerOptions.length ? trainingPlayerOptions.map(function (player) {
            const checked = selectedSet.has(String(player.playerId));
            return '<div class="d-flex justify-content-between align-items-center gap-3 p-3 border-bottom"><div><div class="fw-bold">' + escapeHtml(player.nickName || '') + '</div><div class="text-muted small">' + escapeHtml(player.memberCategory || '') + ' | ' + escapeHtml(player.position || 'No position') + '</div></div><div class="form-check mb-0"><input class="form-check-input training-inline-player-selector" type="checkbox" value="' + escapeHtml(player.playerId || '') + '"' + (checked ? ' checked' : '') + '><label class="form-check-label">Include</label></div></div>';
        }).join('') : '<div class="p-4 text-center text-muted">No team players are available for this training.</div>';
        const allChecked = trainingPlayerOptions.length > 0 && trainingPlayerOptions.every(function (player) {
            return selectedSet.has(String(player.playerId));
        });
        const selectAll = document.getElementById('trainingInlineSelectAll');
        if (selectAll) {
            selectAll.checked = allChecked;
            selectAll.onchange = function () {
                document.querySelectorAll('.training-inline-player-selector').forEach(function (checkbox) {
                    checkbox.checked = selectAll.checked;
                });
            };
        }
    }

    function openAttendanceSection() {
        if (!trainingDetail || !trainingDetail.canManageAttendance) return;
        const section = document.getElementById('trainingAttendanceEditorSection');
        const body = document.getElementById('trainingAttendanceEditorBody');
        if (!section || !body) return;
        body.innerHTML = (trainingDetail.participants || []).map(function (player) {
            return '<tr><td><div class="fw-bold">' + escapeHtml(player.nickName || '') + '</div><div class="text-muted small">' + escapeHtml(player.memberCategory || '') + '</div></td><td><select class="form-select training-attendance-status" data-player-id="' + escapeHtml(player.playerId || '') + '"><option value="PLANNED"' + (player.attendanceStatus === 'PLANNED' ? ' selected' : '') + '>Planned</option><option value="PRESENT"' + (player.attendanceStatus === 'PRESENT' ? ' selected' : '') + '>Present</option><option value="ABSENT"' + (player.attendanceStatus === 'ABSENT' ? ' selected' : '') + '>Absent</option><option value="LATE"' + (player.attendanceStatus === 'LATE' ? ' selected' : '') + '>Late</option><option value="EXCUSED"' + (player.attendanceStatus === 'EXCUSED' ? ' selected' : '') + '>Excused</option></select></td><td><input type="number" min="0" class="form-control training-attendance-minutes" data-player-id="' + escapeHtml(player.playerId || '') + '" value="' + escapeHtml(player.attendanceMinutes == null ? 0 : player.attendanceMinutes) + '"></td><td><input type="text" class="form-control training-attendance-remarks" data-player-id="' + escapeHtml(player.playerId || '') + '" value="' + escapeHtml(player.remarks || '') + '"></td></tr>';
        }).join('');
        section.classList.remove('d-none');
        section.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }

    function closeAttendanceSection() {
        const section = document.getElementById('trainingAttendanceEditorSection');
        if (section) section.classList.add('d-none');
    }

    async function saveTraining() {
        const selectedPlayerIds = Array.from(document.querySelectorAll('.training-inline-player-selector:checked')).map(function (checkbox) {
            return checkbox.value;
        });
        if (!selectedPlayerIds.length) {
            showFeedbackModal('Training Validation', 'Please keep at least one selected player for this training.');
            return;
        }
        const nextStatus = document.getElementById('trainingInlineStatus').value || trainingDetail.status;
        if (String(nextStatus).toUpperCase() === 'COMPLETED' && !canCompleteTrainingFromCurrentAttendance()) {
            showFeedbackModal('Training Validation', 'Every present player must have attended minutes greater than 0 and a training comment before the session can be marked as completed.');
            return;
        }
        try {
            const res = await apiRequest('/training/save', {
                method: 'POST',
                headers: Object.assign({ 'Content-Type': 'application/json' }, getAuthHeaders()),
                body: JSON.stringify({
                    id: document.getElementById('trainingInlineId').value || null,
                    teamId: trainingDetail.teamId,
                    title: document.getElementById('trainingInlineTitle').value.trim(),
                    trainingDate: document.getElementById('trainingInlineDate').value || null,
                    endTime: document.getElementById('trainingInlineEndTime').value || null,
                    venue: document.getElementById('trainingInlineVenue').value.trim(),
                    focus: document.getElementById('trainingInlineFocus').value.trim(),
                    activities: document.getElementById('trainingInlineActivities').value.trim(),
                    accidentsInjuries: document.getElementById('trainingInlineAccidents').value.trim(),
                    notes: document.getElementById('trainingInlineNotes').value.trim(),
                    status: nextStatus,
                    playerIds: selectedPlayerIds
                })
            });
            if (res.code === 200) {
                closeTrainingEditSection();
                showFeedbackModal('Training Saved', 'Training session has been updated successfully.');
                await loadTraining();
                return;
            }
            showFeedbackModal('Training Error', res.msg || 'Unable to save this training right now.');
        } catch (error) {
            showFeedbackModal('Training Error', error.message || 'Unable to save this training right now.');
        }
    }

    async function saveAttendance() {
        try {
            const members = Array.from(document.querySelectorAll('.training-attendance-status')).map(function (select) {
                const playerId = select.getAttribute('data-player-id');
                const minutesInput = document.querySelector('.training-attendance-minutes[data-player-id="' + playerId + '"]');
                const remarksInput = document.querySelector('.training-attendance-remarks[data-player-id="' + playerId + '"]');
                return {
                    playerId: playerId,
                    attendanceStatus: select.value,
                    attendanceMinutes: minutesInput ? Number(minutesInput.value || 0) : 0,
                    remarks: remarksInput ? remarksInput.value.trim() : ''
                };
            });
            const res = await apiRequest('/training/attendance/save', {
                method: 'POST',
                headers: Object.assign({ 'Content-Type': 'application/json' }, getAuthHeaders()),
                body: JSON.stringify({
                    trainingId: trainingDetail.id,
                    members: members
                })
            });
            if (res.code === 200) {
                closeAttendanceSection();
                showFeedbackModal('Attendance Saved', 'Training attendance has been updated successfully.');
                await loadTraining();
                return;
            }
            showFeedbackModal('Attendance Error', res.msg || 'Unable to save training attendance right now.');
        } catch (error) {
            showFeedbackModal('Attendance Error', error.message || 'Unable to save training attendance right now.');
        }
    }

    function toDateTimeLocalValue(value) {
        return value ? String(value).replace(' ', 'T') : '';
    }

    function canCompleteTrainingFromCurrentAttendance() {
        const participants = Array.isArray(trainingDetail && trainingDetail.participants) ? trainingDetail.participants : [];
        const presentPlayers = participants.filter(function (player) {
            return String(player.attendanceStatus || '').toUpperCase() === 'PRESENT';
        });
        return presentPlayers.every(function (player) {
            const minutes = Number(player.attendanceMinutes || 0);
            const remarks = String(player.remarks || '').trim();
            return minutes > 0 && remarks.length > 0;
        });
    }

    function statusToClass(status) {
        const normalized = String(status || '').toUpperCase();
        if (normalized === 'COMPLETED') return 'completed';
        if (normalized === 'CANCELLED') return 'cancelled';
        return 'scheduled';
    }

    function formatStatusLabel(status) {
        const normalized = String(status || '').toUpperCase();
        if (normalized === 'COMPLETED') return 'Completed';
        if (normalized === 'CANCELLED') return 'Cancelled';
        return 'Scheduled';
    }

    function formatAttendanceStatus(status) {
        const normalized = String(status || '').toUpperCase();
        if (normalized === 'PRESENT') return 'Present';
        if (normalized === 'ABSENT') return 'Absent';
        if (normalized === 'LATE') return 'Late';
        if (normalized === 'EXCUSED') return 'Excused';
        return 'Planned';
    }
})();
