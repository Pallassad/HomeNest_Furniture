<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <title><fmt:message key="users.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="common.users" var="crumb"/>
<%-- Đường dẫn trang hiện tại (kèm bộ lọc) để sau khi khóa/xóa quay về đúng chỗ --%>
<c:set var="currentPath" value="/admin/users${empty pageContext.request.queryString ? '' : '?'}${pageContext.request.queryString}"/>
<c:set var="filtered" value="${not empty q or not empty roleFilter or not empty statusFilter}"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div><h1><fmt:message key="common.users"/></h1><p><fmt:message key="users.intro"/></p></div>
                <div class="ph-act">
                    <button type="button" class="btn hide-s js-coming-soon" data-feature="<fmt:message key='users.exportUserList'/>"><svg class="ic"><use href="#i-download"/></svg><fmt:message key="users.export"/></button>
                    <a class="btn pri" href="${ctx}/admin/users/new"><svg class="ic"><use href="#i-plus"/></svg><fmt:message key="common.addUser"/></a>
                </div>
            </div>

            <div class="card">
                <%-- Tab = lối tắt cho bộ lọc vai trò / trạng thái --%>
                <nav class="tabs" aria-label="<fmt:message key='users.quickFilters'/>">
                    <a class="tab ${not filtered ? 'on' : ''}" href="${ctx}/admin/users"><fmt:message key="users.all"/><span class="c">${stats.total}</span></a>
                    <a class="tab ${roleFilter == 'CUSTOMER' and empty statusFilter and empty q ? 'on' : ''}" href="${ctx}/admin/users?role=CUSTOMER"><fmt:message key="common.customers"/><span class="c">${stats.CUSTOMER}</span></a>
                    <a class="tab ${roleFilter == 'STAFF' and empty statusFilter and empty q ? 'on' : ''}" href="${ctx}/admin/users?role=STAFF"><fmt:message key="common.staffPlural"/><span class="c">${stats.STAFF}</span></a>
                    <a class="tab ${roleFilter == 'ADMIN' and empty statusFilter and empty q ? 'on' : ''}" href="${ctx}/admin/users?role=ADMIN"><fmt:message key="common.admin"/><span class="c">${stats.ADMIN}</span></a>
                    <a class="tab ${statusFilter == 'LOCKED' and empty roleFilter and empty q ? 'on' : ''}" href="${ctx}/admin/users?status=LOCKED"><fmt:message key="users.locked"/><span class="c">${stats.LOCKED}</span></a>
                </nav>

                <%-- Thanh công cụ (ẩn khi đang chọn dòng) --%>
                <form class="toolbar" method="get" action="${ctx}/admin/users" role="search" id="toolbar">
                    <label class="tsearch"><svg class="ic"><use href="#i-search"/></svg>
                        <span class="sr-only"><fmt:message key="users.searchUsers"/></span>
                        <input type="search" name="q" maxlength="100" placeholder="<fmt:message key='users.usernameEmailNamePhone'/>" value="<c:out value='${q}'/>">
                    </label>
                    <label class="sr-only" for="fRole"><fmt:message key="common.role"/></label>
                    <select class="inp" id="fRole" name="role" style="width:auto;height:34px">
                        <option value=""><fmt:message key="users.allRoles"/></option>
                        <c:forEach var="r" items="${roles}"><option value="${r}" ${roleFilter == r ? 'selected' : ''}><fmt:message key="role.${r}"/></option></c:forEach>
                    </select>
                    <label class="sr-only" for="fStatus"><fmt:message key="common.status"/></label>
                    <select class="inp" id="fStatus" name="status" style="width:auto;height:34px">
                        <option value=""><fmt:message key="users.allStatuses"/></option>
                        <c:forEach var="s" items="${statuses}"><option value="${s}" ${statusFilter == s ? 'selected' : ''}><fmt:message key="status.${s}"/></option></c:forEach>
                    </select>
                    <button type="submit" class="btn"><svg class="ic"><use href="#i-filter"/></svg><fmt:message key="users.filter"/></button>
                    <c:if test="${filtered}"><a class="btn ghost" href="${ctx}/admin/users"><fmt:message key="users.clearFilters"/></a></c:if>
                    <span class="sp"></span>
                    <span class="muted hide-s"><fmt:message key="users.resultCount"><fmt:param value="${result.total}"/></fmt:message></span>
                </form>

                <%-- Thanh thao tác hàng loạt (hiện khi tích chọn dòng) – các nút là MẪU --%>
                <div class="bulk" id="bulkbar" hidden>
                    <b><span id="selCount">0</span> <fmt:message key="users.selected"/></b>
                    <button type="button" class="btn sm js-coming-soon" data-feature="<fmt:message key='users.lockMultipleAccounts'/>"><fmt:message key="users.lock"/></button>
                    <button type="button" class="btn sm js-coming-soon" data-feature="<fmt:message key='users.unlockMultipleAccounts'/>"><fmt:message key="users.unlock"/></button>
                    <button type="button" class="btn sm js-coming-soon" data-feature="<fmt:message key='users.exportCsv'/>"><fmt:message key="users.exportCsv"/></button>
                    <span style="flex:1"></span>
                    <button type="button" class="btn ghost sm" data-clear-sel><fmt:message key="users.clearSelection"/></button>
                </div>

                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead>
                        <tr>
                            <th class="ck"><input type="checkbox" data-ck-all aria-label="<fmt:message key='users.selectAll'/>"></th>
                            <th><fmt:message key="common.users"/></th><th>Email</th><th><fmt:message key="users.phone"/></th><th><fmt:message key="common.role"/></th><th><fmt:message key="users.permissions"/></th><th><fmt:message key="common.status"/></th>
                            <th><fmt:message key="common.lastSignIn"/></th><th><fmt:message key="common.created"/></th>
                            <th class="act"><span class="sr-only"><fmt:message key="users.actions"/></span></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="u" items="${result.items}">
                            <c:set var="isMe" value="${u.id == sessionScope.currentUser.id}"/>
                            <tr class="${u.locked ? 'locked' : ''}">
                                <td class="ck"><input type="checkbox" data-ck value="${u.id}" aria-label="<fmt:message key='users.selectRow'><fmt:param value='${fn:escapeXml(u.username)}'/></fmt:message>"></td>
                                <td>
                                    <div class="who-cell">
                                        <div class="av avc${u.id % 7}"><c:out value="${u.initials}"/></div>
                                        <div><b><c:out value="${u.fullName}"/><c:if test="${isMe}"><span class="me"><fmt:message key="users.you"/></span></c:if></b><span>@<c:out value="${u.username}"/></span></div>
                                    </div>
                                </td>
                                <td><c:out value="${u.email}"/></td>
                                <td class="mono"><c:out value="${empty u.phone ? '—' : u.phone}"/></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${u.role == 'ADMIN'}"><span class="tag dark"><fmt:message key="role.ADMIN.short"/></span></c:when>
                                        <c:when test="${u.role == 'STAFF'}"><span class="tag blue"><fmt:message key="role.STAFF.short"/></span></c:when>
                                        <c:otherwise><span class="tag"><fmt:message key="role.CUSTOMER.short"/></span></c:otherwise>
                                    </c:choose>
                                </td>
                                <%-- Số chức năng quản trị được cấp (Staff: x/20, Admin: toàn quyền) --%>
                                <td class="num">
                                    <c:choose>
                                        <c:when test="${u.role == 'ADMIN'}"><span class="muted"><fmt:message key="users.perm.all"/></span></c:when>
                                        <c:when test="${u.role == 'STAFF'}"><span class="mono" title="<fmt:message key='users.perm.countTitle'/>">${empty permCounts[u.id] ? 0 : permCounts[u.id]}/${permTotal}</span></c:when>
                                        <c:otherwise><span class="muted">—</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td><span class="st ${u.locked ? 'critical' : 'good'}"><fmt:message key="${u.locked ? 'status.LOCKED.short' : 'status.ACTIVE.short'}"/></span></td>
                                <td class="muted"><c:choose><c:when test="${empty u.lastLoginAt}"><fmt:message key="user.neverSignedIn"/></c:when><c:otherwise><c:out value="${u.lastLoginAtText}"/></c:otherwise></c:choose></td>
                                <td class="muted"><c:out value="${u.createdAtText}"/></td>
                                <td class="act">
                                    <button type="button" class="row-btn" data-pop="menu${u.id}" aria-label="<fmt:message key='users.actionsFor'><fmt:param value='${fn:escapeXml(u.username)}'/></fmt:message>"><svg class="ic"><use href="#i-ellipsis"/></svg></button>
                                    <div class="pop" id="menu${u.id}">
                                        <a href="${ctx}/admin/users/edit?id=${u.id}"><svg class="ic"><use href="#i-pencil"/></svg><fmt:message key="users.editDetails"/></a>
                                        <button type="button" class="js-coming-soon" data-feature="<fmt:message key='users.sendPasswordResetEmail'/>"><svg class="ic"><use href="#i-mail"/></svg><fmt:message key="users.sendPasswordResetEmail"/></button>
                                        <c:if test="${not isMe}">
                                            <form action="${ctx}/admin/users/toggle-lock" method="post">
                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="id" value="${u.id}">
                                                <input type="hidden" name="back" value="<c:out value='${currentPath}'/>">
                                                <c:set var="lockAct" value="${u.locked ? 'unlock' : 'lock'}"/>
                                                <button type="submit"
                                                        data-confirm="<fmt:message key='users.confirm.${lockAct}.title'><fmt:param value='${fn:escapeXml(u.username)}'/></fmt:message>|<fmt:message key='users.confirm.${lockAct}.msg'/>"
                                                        data-confirm-ok="<fmt:message key='users.${lockAct}Account'/>">
                                                    <svg class="ic"><use href="#i-${u.locked ? 'lock-open' : 'lock'}"/></svg><fmt:message key="users.${lockAct}Account"/>
                                                </button>
                                            </form>
                                            <hr>
                                            <form action="${ctx}/admin/users/delete" method="post">
                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="id" value="${u.id}">
                                                <input type="hidden" name="back" value="<c:out value='${currentPath}'/>">
                                                <button type="submit" class="danger"
                                                        data-confirm="<fmt:message key='users.confirm.delete.title'><fmt:param value='${fn:escapeXml(u.username)}'/></fmt:message>|<fmt:message key='users.confirm.delete.msg'/>"
                                                        data-confirm-ok="<fmt:message key='users.deletePermanently'/>">
                                                    <svg class="ic"><use href="#i-trash-2"/></svg><fmt:message key="users.delete"/>
                                                </button>
                                            </form>
                                        </c:if>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty result.items}">
                            <tr><td colspan="10"><div class="empty"><b><fmt:message key="users.noOneMatchesThese"/></b><fmt:message key="users.tryRemovingSomeFilters"/>&#32;<a class="u" href="${ctx}/admin/users" style="color:var(--accent-ink)"><fmt:message key="users.viewFullList"/></a>.</div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>

                <div class="tfoot">
                    <span>
                        <c:choose>
                            <c:when test="${result.total == 0}"><fmt:message key="users.noResults"/></c:when>
                            <c:otherwise><fmt:message key="users.showing"><fmt:param value="${result.offset + 1}"/><fmt:param value="${result.offset + fn:length(result.items)}"/><fmt:param value="${result.total}"/></fmt:message></c:otherwise>
                        </c:choose>
                    </span>
                    <c:if test="${result.totalPages > 1}">
                        <c:url var="baseUrl" value="/admin/users">
                            <c:param name="q" value="${q}"/>
                            <c:param name="role" value="${roleFilter}"/>
                            <c:param name="status" value="${statusFilter}"/>
                        </c:url>
                        <nav class="pager" aria-label="<fmt:message key='users.pagination'/>">
                            <c:choose>
                                <c:when test="${result.hasPrev}"><a class="pg" href="${baseUrl}&amp;page=${result.page - 1}" aria-label="<fmt:message key='users.previousPage'/>">‹</a></c:when>
                                <c:otherwise><span class="pg off">‹</span></c:otherwise>
                            </c:choose>
                            <c:forEach var="p" begin="1" end="${result.totalPages}">
                                <c:choose>
                                    <c:when test="${p == result.page}"><span class="pg on" aria-current="page">${p}</span></c:when>
                                    <c:otherwise><a class="pg" href="${baseUrl}&amp;page=${p}">${p}</a></c:otherwise>
                                </c:choose>
                            </c:forEach>
                            <c:choose>
                                <c:when test="${result.hasNext}"><a class="pg" href="${baseUrl}&amp;page=${result.page + 1}" aria-label="Trang sau">›</a></c:when>
                                <c:otherwise><span class="pg off">›</span></c:otherwise>
                            </c:choose>
                        </nav>
                    </c:if>
                </div>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
