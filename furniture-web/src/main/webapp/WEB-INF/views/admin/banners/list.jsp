<%-- Quản lý banner trang chủ (F10, chỉ ADMIN). Cột Hiển thị tính theo giờ hiện tại:
     Đang chạy / Chưa tới giờ / Hết hạn / Đã tắt (Banner.getState()). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <title><fmt:message key="banners.admin.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="nav.homeBanners" var="crumb"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div><h1><fmt:message key="nav.homeBanners"/></h1><p><fmt:message key="banners.admin.intro"/></p></div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/" target="_blank" rel="noopener"><svg class="ic"><use href="#i-eye"/></svg><fmt:message key="banners.admin.viewHome"/></a>
                    <a class="btn pri" href="${ctx}/admin/banners/new"><svg class="ic"><use href="#i-plus"/></svg><fmt:message key="banners.admin.add"/></a>
                </div>
            </div>

            <div class="card">
                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead>
                        <tr>
                            <th class="num"><fmt:message key="banners.admin.order"/></th>
                            <th><fmt:message key="banners.admin.banner"/></th>
                            <th><fmt:message key="banners.admin.schedule"/></th>
                            <th><fmt:message key="banners.admin.state"/></th>
                            <th class="act"><span class="sr-only"><fmt:message key="users.actions"/></span></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="b" items="${banners}">
                            <c:set var="state" value="${b.state}"/>
                            <tr class="${state == 'LIVE' ? '' : 'locked'}">
                                <td class="num mono">${b.sortOrder}</td>
                                <td>
                                    <div class="media-cell">
                                        <img class="media-thumb wide" src="${fn:startsWith(b.imageUrl, '/') ? ctx : ''}<c:out value='${b.imageUrl}'/>" alt="" loading="lazy">
                                        <div><b><c:out value="${b.title}"/></b>
                                            <c:if test="${not empty b.linkUrl}"><br><span class="muted mono"><c:out value="${b.linkUrl}"/></span></c:if></div>
                                    </div>
                                </td>
                                <td class="mono">
                                    <c:out value="${b.startAtText}"/> →
                                    <c:choose>
                                        <c:when test="${empty b.endAtText}"><fmt:message key="banners.admin.noEnd"/></c:when>
                                        <c:otherwise><c:out value="${b.endAtText}"/></c:otherwise>
                                    </c:choose>
                                </td>
                                <td><span class="st ${state == 'LIVE' ? 'good' : (state == 'SCHEDULED' ? 'info' : 'warning')}"><fmt:message key="banners.state.${state}"/></span></td>
                                <td class="act">
                                    <button type="button" class="row-btn" data-pop="bnMenu${b.id}" aria-label="<fmt:message key='banners.admin.actionsFor'><fmt:param value='${fn:escapeXml(b.title)}'/></fmt:message>"><svg class="ic"><use href="#i-ellipsis"/></svg></button>
                                    <div class="pop" id="bnMenu${b.id}">
                                        <a href="${ctx}/admin/banners/edit?id=${b.id}"><svg class="ic"><use href="#i-pencil"/></svg><fmt:message key="banners.admin.edit"/></a>
                                        <form action="${ctx}/admin/banners/toggle" method="post">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${b.id}">
                                            <button type="submit"><svg class="ic"><use href="#i-${b.active ? 'lock' : 'lock-open'}"/></svg><fmt:message key="${b.active ? 'banners.admin.turnOff' : 'banners.admin.turnOn'}"/></button>
                                        </form>
                                        <hr>
                                        <form action="${ctx}/admin/banners/delete" method="post">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${b.id}">
                                            <button type="submit" class="danger"
                                                    data-confirm="<fmt:message key='banners.admin.confirmDelete.title'><fmt:param value='${fn:escapeXml(b.title)}'/></fmt:message>|<fmt:message key='banners.admin.confirmDelete.msg'/>"
                                                    data-confirm-ok="<fmt:message key='banners.admin.delete'/>">
                                                <svg class="ic"><use href="#i-x"/></svg><fmt:message key="banners.admin.delete"/>
                                            </button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty banners}">
                            <tr><td colspan="5"><div class="empty"><b><fmt:message key="banners.admin.empty"/></b><fmt:message key="banners.admin.emptyHint"/><br><a class="u" href="${ctx}/admin/banners/new" style="color:var(--accent-ink)"><fmt:message key="banners.admin.add"/></a></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
                <div class="tfoot"><span><fmt:message key="banners.admin.count"><fmt:param value="${fn:length(banners)}"/></fmt:message></span></div>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
