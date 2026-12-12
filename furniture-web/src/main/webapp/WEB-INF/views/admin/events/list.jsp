<%-- Quản lý sự kiện vòng quay may mắn (chỉ ADMIN). Trạng thái dùng chung khóa banners.state.*.
     Sự kiện đã có người quay thì không xóa được (EventService.delete), chỉ tắt.
     10/12 (@huy): tên / mã người dùng nhập trong fmt:param bọc fn:escapeXml (chống XSS). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <title><fmt:message key="events.admin.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="nav.events" var="crumb"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div><h1><fmt:message key="nav.events"/></h1><p><fmt:message key="events.admin.intro"/></p></div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/events" target="_blank" rel="noopener"><svg class="ic"><use href="#i-eye"/></svg><fmt:message key="events.admin.viewPage"/></a>
                    <a class="btn pri" href="${ctx}/admin/events/new"><svg class="ic"><use href="#i-plus"/></svg><fmt:message key="events.admin.add"/></a>
                </div>
            </div>

            <div class="card">
                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead>
                        <tr>
                            <th><fmt:message key="events.admin.event"/></th>
                            <th><fmt:message key="events.admin.schedule"/></th>
                            <th><fmt:message key="events.admin.prizes"/></th>
                            <th class="num"><fmt:message key="events.admin.spins"/></th>
                            <th><fmt:message key="events.admin.state"/></th>
                            <th class="act"><span class="sr-only"><fmt:message key="users.actions"/></span></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="e" items="${events}">
                            <c:set var="state" value="${e.state}"/>
                            <c:set var="total" value="${e.totalWeight}"/>
                            <tr class="${state == 'LIVE' ? '' : 'locked'}">
                                <td><b><c:out value="${e.title}"/></b>
                                    <c:if test="${not empty e.description}"><br><span class="muted"><c:out value="${e.description}"/></span></c:if></td>
                                <td class="mono"><c:out value="${e.startAtText}"/> →<br><c:out value="${e.endAtText}"/></td>
                                <td>
                                    <c:forEach var="p" items="${e.prizes}">
                                        <div><c:out value="${p.label}"/>
                                            <span class="muted mono">· <c:out value="${empty p.coupon ? '—' : p.coupon.code}"/> ·
                                                <fmt:formatNumber value="${p.weight * 100.0 / total}" maxFractionDigits="1"/>%</span></div>
                                    </c:forEach>
                                </td>
                                <td class="num mono">${empty spinCounts[e.id] ? 0 : spinCounts[e.id]}</td>
                                <td><span class="st ${state == 'LIVE' ? 'good' : (state == 'SCHEDULED' ? 'info' : 'warning')}"><fmt:message key="banners.state.${state}"/></span></td>
                                <td class="act">
                                    <button type="button" class="row-btn" data-pop="evMenu${e.id}" aria-label="<fmt:message key='events.admin.actionsFor'><fmt:param value='${fn:escapeXml(e.title)}'/></fmt:message>"><svg class="ic"><use href="#i-ellipsis"/></svg></button>
                                    <div class="pop" id="evMenu${e.id}">
                                        <a href="${ctx}/admin/events/edit?id=${e.id}"><svg class="ic"><use href="#i-pencil"/></svg><fmt:message key="events.admin.edit"/></a>
                                        <form action="${ctx}/admin/events/toggle" method="post">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${e.id}">
                                            <button type="submit"><svg class="ic"><use href="#i-${e.active ? 'lock' : 'lock-open'}"/></svg><fmt:message key="${e.active ? 'events.admin.turnOff' : 'events.admin.turnOn'}"/></button>
                                        </form>
                                        <hr>
                                        <form action="${ctx}/admin/events/delete" method="post">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${e.id}">
                                            <button type="submit" class="danger"
                                                    data-confirm="<fmt:message key='events.admin.confirmDelete.title'><fmt:param value='${fn:escapeXml(e.title)}'/></fmt:message>|<fmt:message key='events.admin.confirmDelete.msg'/>"
                                                    data-confirm-ok="<fmt:message key='events.admin.delete'/>">
                                                <svg class="ic"><use href="#i-x"/></svg><fmt:message key="events.admin.delete"/>
                                            </button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty events}">
                            <tr><td colspan="6"><div class="empty"><b><fmt:message key="events.admin.empty"/></b><br><a class="u" href="${ctx}/admin/events/new" style="color:var(--accent-ink)"><fmt:message key="events.admin.add"/></a></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
                <div class="tfoot"><span><fmt:message key="events.admin.count"><fmt:param value="${fn:length(events)}"/></fmt:message></span></div>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
