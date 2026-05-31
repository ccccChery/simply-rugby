(function () {
    const API_BASE = 'http://localhost:8000';

    function parseJwt(token) {
        try {
            const base64Url = token.split('.')[1];
            const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
            const jsonPayload = decodeURIComponent(window.atob(base64).split('').map(function (c) {
                return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2);
            }).join(''));
            return JSON.parse(jsonPayload);
        } catch (e) {
            return null;
        }
    }

    function getMenuIcon(icon) {
        const iconMap = {
            user: 'bi-person',
            users: 'bi-people',
            people: 'bi-people',
            setting: 'bi-gear',
            settings: 'bi-gear',
            megaphone: 'bi-megaphone',
            collection: 'bi-collection',
            bag: 'bi-bag',
            shield: 'bi-shield-shaded'
        };

        if (!icon) {
            return 'bi-circle';
        }
        if (icon.startsWith('bi-')) {
            return icon;
        }
        return iconMap[icon] || ('bi-' + icon);
    }

    function getMenuDisplayName(menu) {
        const labelMap = {
            'system:user': 'User Management',
            'system:role': 'Role Management',
            'system:func': 'Permission Management',
            'player:main': 'Player',
            'player:menu': 'Player',
            'content:main': 'Public Information Management',
            'banner:menu': 'Banner Management',
            'product:menu': 'Home Player Cards'
        };
        return labelMap[menu.funcKey] || menu.name || 'Menu';
    }

    function normalizeParentName(parentName) {
        if (parentName === 'Content Management') {
            return 'Public Information Management';
        }
        if (parentName === 'Member Management' || parentName === '系统管理') {
            return '';
        }
        return parentName || 'Management';
    }

    function normalizeSystemRole(roleName) {
        const value = String(roleName == null ? '' : roleName).trim().toLowerCase();
        if (value === 'membership secretary' || value === 'member secretary' || value === 'admin') {
            return 'member secretary';
        }
        if (value === 'schedule assistant' || value === 'fixture secretary') {
            return 'schedule assistant';
        }
        if (value === 'coach') {
            return 'coach';
        }
        return 'member';
    }

    function shouldRenderManagementMenu(menu, currentSystemRole) {
        const funcKey = menu.funcKey || '';
        const routePath = (menu.path || '').toLowerCase();
        const menuName = (menu.name || '').toLowerCase();
        const displayName = getMenuDisplayName(menu).toLowerCase();

        if ((funcKey === 'user:profile' || routePath.includes('my-profile')) && currentSystemRole === 'member secretary') {
            return false;
        }
        if (funcKey === 'system:team' || routePath.includes('team-list')) {
            return false;
        }
        if (funcKey === 'system:fixture' || routePath.includes('fixture-list') || routePath.includes('fixture-detail') || routePath.includes('match-performance')) {
            return false;
        }
        if (funcKey === 'system:training' || routePath.includes('training-list') || routePath.includes('training-detail')) {
            return false;
        }
        if (funcKey === 'system:role' || routePath.includes('role-list')) {
            return false;
        }
        if (funcKey === 'system:func' || routePath.includes('funcs-list')) {
            return false;
        }
        if (funcKey.startsWith('player:')) {
            return false;
        }
        if (routePath === 'player' || routePath === '/player' || routePath.includes('player_list')) {
            return false;
        }
        if (menuName.includes('player') || displayName === 'player' || displayName.includes('player manage')) {
            return false;
        }
        return true;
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

    function buildPublicMenuHtml(isLoggedIn) {
        let html = `
            <li class="nav-item mb-1"><a href="${rootRelative('index.html')}" class="nav-link text-dark border-bottom"><i class="bi bi-house-door me-2"></i>Home</a></li>
            <li class="nav-item mb-1"><a href="${rootRelative('player_list.html')}" class="nav-link text-dark border-bottom"><i class="bi bi-person-badge me-2"></i>Player</a></li>
            <li class="nav-item mb-1"><a href="${rootRelative('pages/team-list.html')}" class="nav-link text-dark border-bottom"><i class="bi bi-shield-shaded me-2"></i>Team</a></li>
            <li class="nav-item mb-1"><a href="${rootRelative('pages/fixture-list.html')}" class="nav-link text-dark border-bottom"><i class="bi bi-calendar-event me-2"></i>Schedule</a></li>
        `;

        if (isLoggedIn) {
            html += `
                <li class="nav-item mb-1"><a href="${rootRelative('pages/messages.html')}" class="nav-link text-dark border-bottom"><i class="bi bi-envelope me-2"></i>Messages</a></li>
                <li class="nav-item mb-1"><a href="${rootRelative('pages/training-list.html')}" class="nav-link text-dark border-bottom"><i class="bi bi-activity me-2"></i>Training</a></li>
            `;
        }
        return html;
    }

    function buildAuthorizedMenuTree(menuList, currentSystemRole) {
        let html = '';
        menuList.forEach(function (menu) {
            if (!shouldRenderManagementMenu(menu, currentSystemRole)) {
                return;
            }

            if (menu.type === 1) {
                const filteredChildren = (menu.children || []).filter(function (child) {
                    return shouldRenderManagementMenu(child, currentSystemRole);
                });
                if (menu.funcKey === 'system:main') {
                    html += buildAuthorizedMenuTree(filteredChildren, currentSystemRole);
                    return;
                }
                const childHtml = buildAuthorizedMenuTree(filteredChildren, currentSystemRole);
                if (childHtml) {
                    html += `
                        <li class="nav-item mb-1">
                            <a class="nav-link text-dark d-flex justify-content-between align-items-center border-bottom menu-group-toggle" data-bs-toggle="collapse" href="#group_${menu.id}" role="button" aria-expanded="false" aria-controls="group_${menu.id}">
                                <span><i class="bi ${getMenuIcon(menu.icon)} me-2"></i>${getMenuDisplayName(menu)}</span>
                                <i class="bi bi-chevron-right small menu-chevron"></i>
                            </a>
                            <div class="collapse" id="group_${menu.id}">
                                <ul class="nav flex-column ms-3">${childHtml}</ul>
                            </div>
                        </li>
                    `;
                }
                return;
            }

            if (menu.type === 2) {
                const parentName = normalizeParentName(menu.parentName || getMenuDisplayName(menu));
                html += `
                    <li class="nav-item mb-1">
                        <a href="#" class="nav-link text-dark border-bottom app-route-link"
                           data-route="${menu.path || ''}"
                           data-title="${getMenuDisplayName(menu)}"
                           data-parent="${parentName}">
                            <i class="bi ${getMenuIcon(menu.icon)} me-2"></i>${getMenuDisplayName(menu)}
                        </a>
                    </li>
                `;
            }
        });
        return html;
    }

    function buildIndexUrl(route, title, parent) {
        const params = new URLSearchParams();
        params.set('route', route);
        if (title) {
            params.set('title', title);
        }
        if (parent) {
            params.set('parent', parent);
        }
        return rootRelative('index.html?' + params.toString());
    }

    function ensureChromeMenuStyles() {
        if (document.getElementById('appChromeMenuStyles')) {
            return;
        }
        const style = document.createElement('style');
        style.id = 'appChromeMenuStyles';
        style.textContent = `
            .menu-group-toggle{
                border-radius:16px;
                transition:background-color .22s ease,color .22s ease;
            }
            .menu-group-toggle:hover{
                background:rgba(46,92,58,.06);
            }
            .menu-group-toggle.is-open{
                background:rgba(46,92,58,.08);
                color:#1f422a !important;
            }
            .menu-chevron{
                transition:transform .24s ease;
            }
            .menu-chevron.rotated{
                transform:rotate(90deg);
            }
            #sidebarNavMenu .collapse{
                transition:height .24s ease;
            }
        `;
        document.head.appendChild(style);
    }

    window.AppChrome = {
        init: function () {
            ensureChromeMenuStyles();
            const token = localStorage.getItem('token');
            const payload = token ? parseJwt(token) : null;
            const isLoggedIn = !!payload;

            const $noLoginArea = $('#noLoginArea');
            const $loggedInArea = $('#loggedInArea');
            const $welcomeText = $('#welcomeText');
            const $sidebarNavMenu = $('#sidebarNavMenu');

            if (isLoggedIn) {
                $noLoginArea.addClass('d-none');
                $loggedInArea.removeClass('d-none');
                $welcomeText.text('Welcome, ' + (payload.nickName || payload.email || 'Member'));
            } else {
                localStorage.removeItem('token');
                $noLoginArea.removeClass('d-none');
            }

            let currentSystemRole = 'member';

            function renderMenu(menuList) {
                let html = buildPublicMenuHtml(isLoggedIn);
                if (isLoggedIn && menuList.length > 0) {
                    html += buildAuthorizedMenuTree(menuList, currentSystemRole);
                }
                $sidebarNavMenu.html(html);
            }

            renderMenu([]);

            if (isLoggedIn) {
                $.ajax({
                    url: API_BASE + '/user/getUserInfo',
                    type: 'GET',
                    headers: { Authorization: 'Bearer ' + token },
                    success: function (res) {
                        currentSystemRole = normalizeSystemRole(res && res.data ? res.data.systemRoleName : '');
                    },
                    complete: function () {
                        $.ajax({
                            url: API_BASE + '/func/getMenu',
                            type: 'GET',
                            headers: { Authorization: 'Bearer ' + token },
                            success: function (res) {
                                renderMenu(Array.isArray(res.data) ? res.data : []);
                            },
                            error: function (xhr) {
                                if (xhr.status === 401) {
                                    localStorage.removeItem('token');
                                    window.location.reload();
                                }
                            }
                        });
                    }
                });
            }

            $('#logoutBtn').on('click', function () {
                localStorage.removeItem('token');
                window.location.href = rootRelative('index.html');
            });

            $('.top-navbar .bi-envelope').css('cursor', 'pointer').on('click', function () {
                if (!isLoggedIn) {
                    window.location.href = rootRelative('login_bootstrap.html');
                    return;
                }
                window.location.href = rootRelative('pages/messages.html');
            });

            $(document).on('click', '.app-route-link', function (e) {
                e.preventDefault();
                const route = $(this).data('route');
                const title = $(this).data('title');
                const parent = $(this).data('parent');
                const routeMap = {
                    player: 'player_list.html',
                    user: 'pages/user-list.html'
                };
                const finalPath = routeMap[route] || route;

                if (!finalPath) {
                    return;
                }

                if (
                    finalPath === 'pages/team-list.html' ||
                    finalPath === 'pages/fixture-list.html' ||
                    finalPath.startsWith('pages/fixture-detail.html') ||
                    finalPath.startsWith('pages/match-performance.html') ||
                    finalPath === 'pages/messages.html' ||
                    finalPath === 'pages/training-list.html' ||
                    finalPath.startsWith('pages/training-detail.html')
                ) {
                    window.location.href = rootRelative(finalPath);
                    return;
                }

                if (finalPath.startsWith('pages/')) {
                    window.location.href = buildIndexUrl(finalPath, title, parent);
                    return;
                }

                window.location.href = rootRelative(finalPath);
            });

            $(document).on('shown.bs.collapse hidden.bs.collapse', '#sidebarNavMenu .collapse', function () {
                const trigger = $('a[href="#' + this.id + '"]');
                const icon = trigger.find('.menu-chevron');
                const isOpen = $(this).hasClass('show');
                icon.toggleClass('rotated', isOpen);
                trigger.toggleClass('is-open', isOpen);
            });
        }
    };
})();
