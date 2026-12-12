<%-- Quản lý showroom (F11, UC29, chỉ ADMIN). Xóa showroom đã có lịch hẹn thì EJB chỉ chuyển sang Đang ẩn. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <title><fmt:message key="showroom.admin.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="showroom.admin.crumb" var="crumb"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div><h1><fmt:message key="showroom.admin.crumb"/></h1><p><fmt:message key="showroom.admin.intro"/></p></div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/showrooms" target="_blank" rel="noopener"><svg class="ic"><use href="#i-eye"/></svg><fmt:message key="showroom.admin.viewPublic"/></a>
                    <a class="btn pri" href="${ctx}/admin/showrooms/new"><svg class="ic"><use href="#i-plus"/></svg><fmt:message key="showroom.admin.add"/></a>
                </div>
            </div>

            <div class="card">
                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead>
                        <tr>
                            <th><fmt:message key="showroom.admin.name"/></th>
                            <th><fmt:message key="showroom.address"/></th>
                            <th><fmt:message key="showroom.phone"/></th>
                            <th><fmt:message key="showroom.hours"/></th>
                            <th><fmt:message key="common.status"/></th>
                            <th class="act"><span class="sr-only"><fmt:message key="users.actions"/></span></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="s" items="${showrooms}">
                            <tr class="${s.active ? '' : 'locked'}">
                                <td><b><c:out value="${s.name}"/></b><br><span class="muted"><c:out value="${s.province}"/></span></td>
                                <td class="wrap-cell"><c:out value="${s.address}"/></td>
                                <td class="mono"><c:out value="${s.phone}"/></td>
                                <td class="mono"><c:out value="${s.hoursText}"/></td>
                                <td><span class="st ${s.active ? 'good' : 'warning'}"><fmt:message key="showroom.status.${s.status}"/></span></td>
                                <td class="act">
                                    <button type="button" class="row-btn" data-pop="srMenu${s.id}" aria-label="<fmt:message key='showroom.admin.actionsFor'><fmt:param value='${fn:escapeXml(s.name)}'/></fmt:message>"><svg class="ic"><use href="#i-ellipsis"/></svg></button>
                                    <div class="pop" id="srMenu${s.id}">
                                        <a href="${ctx}/admin/showrooms/edit?id=${s.id}"><svg class="ic"><use href="#i-pencil"/></svg><fmt:message key="showroom.admin.edit"/></a>
                                        <a href="${ctx}/admin/appointments?showroomId=${s.id}"><svg class="ic"><use href="#i-calendar"/></svg><fmt:message key="showroom.admin.viewAppts"/></a>
                                        <form action="${ctx}/admin/showrooms/toggle" method="post">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${s.id}">
                                            <button type="submit"><svg class="ic"><use href="#i-${s.active ? 'lock' : 'lock-open'}"/></svg><fmt:message key="${s.active ? 'showroom.admin.hide' : 'showroom.admin.show'}"/></button>
                                        </form>
                                        <hr>
                                        <form action="${ctx}/admin/showrooms/delete" method="post">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${s.id}">
                                            <button type="submit" class="danger"
                                                    data-confirm="<fmt:message key='showroom.admin.confirmDelete.title'><fmt:param value='${fn:escapeXml(s.name)}'/></fmt:message>|<fmt:message key='showroom.admin.confirmDelete.msg'/>"
                                                    data-confirm-ok="<fmt:message key='showroom.admin.delete'/>">
                                                <svg class="ic"><use href="#i-x"/></svg><fmt:message key="showroom.admin.delete"/>
                                            </button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty showrooms}">
                            <tr><td colspan="6"><div class="empty"><b><fmt:message key="showroom.admin.empty"/></b><a class="u" href="${ctx}/admin/showrooms/new" style="color:var(--accent-ink)"><fmt:message key="showroom.admin.add"/></a></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
                <div class="tfoot"><span><fmt:message key="showroom.admin.count"><fmt:param value="${fn:length(showrooms)}"/></fmt:message></span></div>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
