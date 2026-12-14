<%-- Danh sách yêu cầu thu cũ đổi mới (F13 – Phạm Nhựt Gia Huy, STAFF + ADMIN): tab theo trạng thái, tìm theo mã, khách, SĐT. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/tradein.css?v=1" rel="stylesheet">
    <title><fmt:message key="tradein.admin.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="tradein.admin.title" var="crumb"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div><h1><fmt:message key="tradein.admin.title"/></h1></div>
            </div>

            <div class="card">
                <nav class="tabs">
                    <a class="tab ${empty status ? 'on' : ''}" href="${ctx}/admin/trade-ins"><fmt:message key="warranty.admin.all"/><span class="c">${empty counts.ALL ? 0 : counts.ALL}</span></a>
                    <c:forEach var="s" items="${statuses}">
                        <a class="tab ${status == s ? 'on' : ''}" href="${ctx}/admin/trade-ins?status=${s}"><fmt:message key="tradein.status.${s}"/><span class="c">${empty counts[s] ? 0 : counts[s]}</span></a>
                    </c:forEach>
                </nav>

                <form class="toolbar" method="get" action="${ctx}/admin/trade-ins" role="search">
                    <c:if test="${not empty status}"><input type="hidden" name="status" value="<c:out value='${status}'/>"></c:if>
                    <label class="tsearch"><svg class="ic"><use href="#i-search"/></svg>
                        <span class="sr-only"><fmt:message key="tradein.admin.search"/></span>
                        <input type="search" name="q" maxlength="100" placeholder="<fmt:message key='tradein.admin.search'/>" value="<c:out value='${q}'/>">
                    </label>
                    <button type="submit" class="btn"><svg class="ic"><use href="#i-filter"/></svg><fmt:message key="users.filter"/></button>
                    <c:if test="${not empty q or not empty status}"><a class="btn ghost" href="${ctx}/admin/trade-ins"><fmt:message key="users.clearFilters"/></a></c:if>
                </form>

                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead>
                        <tr>
                            <th><fmt:message key="tradein.col.code"/></th>
                            <th><fmt:message key="tradein.col.customer"/></th>
                            <th><fmt:message key="tradein.col.type"/></th>
                            <th><fmt:message key="tradein.col.grade"/></th>
                            <th><fmt:message key="tradein.col.price"/></th>
                            <th><fmt:message key="tradein.col.method"/></th>
                            <th><fmt:message key="tradein.col.status"/></th>
                            <th><fmt:message key="tradein.col.created"/></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="r" items="${result.items}">
                            <c:set var="s" value="${r.status}"/>
                            <tr>
                                <td><a class="mono u" href="${ctx}/admin/trade-ins/view?id=${r.id}"><c:out value="${r.code}"/></a></td>
                                <td><c:out value="${r.user.fullName}"/>&#32;<span class="muted">@<c:out value="${r.user.username}"/></span></td>
                                <td><c:choose><c:when test="${not empty r.finalType}"><c:out value="${r.finalType.name}"/></c:when><c:when test="${not empty r.type}"><c:out value="${r.type.name}"/></c:when><c:otherwise><span class="muted"><fmt:message key="tradein.admin.unclassified"/></span></c:otherwise></c:choose></td>
                                <td><c:choose><c:when test="${not empty r.finalGrade}">${r.finalGrade}</c:when><c:when test="${not empty r.grade}">${r.grade}</c:when><c:otherwise>—</c:otherwise></c:choose></td>
                                <td class="mono"><c:choose><c:when test="${not empty r.shownPrice}"><fmt:formatNumber value="${r.shownPrice}" maxFractionDigits="0"/></c:when><c:otherwise>—</c:otherwise></c:choose></td>
                                <td><fmt:message key="tradein.method.${r.method}"/></td>
                                <td><span class="st ${s == 'NEW' ? 'warning' : s == 'COMPLETED' ? 'good' : s == 'REJECTED' or s == 'DECLINED' ? 'critical' : s == 'CANCELLED' ? '' : 'info'}"><fmt:message key="tradein.status.${s}"/></span></td>
                                <td class="mono"><c:out value="${r.createdAtText}"/></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty result.items}">
                            <tr><td colspan="8"><div class="empty"><b><fmt:message key="tradein.admin.empty"/></b></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>

                <c:url var="baseUrl" value="/admin/trade-ins">
                    <c:param name="q" value="${q}"/>
                    <c:param name="status" value="${status}"/>
                </c:url>
                <%@ include file="/WEB-INF/views/admin/_pager.jspf" %>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
<script src="${ctx}/assets/js/tradein.js?v=1"></script>
</body>
</html>
