<%-- Danh sách yêu cầu báo giá B2B (F9 – Nguyễn Ngọc Tường Vy, STAFF + ADMIN): tab theo trạng thái có số đếm, ô tìm. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <title><fmt:message key="quotes.admin.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="quotes.admin.crumb" var="crumb"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div><h1><fmt:message key="common.businessQuotes"/></h1><p><fmt:message key="quotes.admin.intro"/></p></div>
                <div class="ph-act">
                    <a class="btn pri" href="${ctx}/admin/quotes/new"><svg class="ic"><use href="#i-plus"/></svg><fmt:message key="quotes.admin.new"/></a>
                </div>
            </div>

            <div class="card">
                <nav class="tabs">
                    <a class="tab ${empty status ? 'on' : ''}" href="${ctx}/admin/quotes"><fmt:message key="quotes.tab.all"/><span class="c">${empty counts.ALL ? 0 : counts.ALL}</span></a>
                    <c:forEach var="s" items="${statuses}">
                        <a class="tab ${status == s ? 'on' : ''}" href="${ctx}/admin/quotes?status=${s}"><fmt:message key="quotes.status.${s}"/><span class="c">${empty counts[s] ? 0 : counts[s]}</span></a>
                    </c:forEach>
                </nav>

                <form class="toolbar" method="get" action="${ctx}/admin/quotes" role="search">
                    <c:if test="${not empty status}"><input type="hidden" name="status" value="<c:out value='${status}'/>"></c:if>
                    <label class="tsearch"><svg class="ic"><use href="#i-search"/></svg>
                        <span class="sr-only"><fmt:message key="quotes.admin.search"/></span>
                        <input type="search" name="q" maxlength="100" placeholder="<fmt:message key='quotes.admin.search'/>" value="<c:out value='${q}'/>">
                    </label>
                    <button type="submit" class="btn"><svg class="ic"><use href="#i-filter"/></svg><fmt:message key="users.filter"/></button>
                    <c:if test="${not empty q or not empty status}"><a class="btn ghost" href="${ctx}/admin/quotes"><fmt:message key="users.clearFilters"/></a></c:if>
                </form>

                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead>
                        <tr>
                            <th><fmt:message key="quotes.col.code"/></th>
                            <th><fmt:message key="quotes.col.company"/></th>
                            <th><fmt:message key="quotes.col.contact"/></th>
                            <th><fmt:message key="quotes.field.spaceGroup"/></th>
                            <th><fmt:message key="quotes.col.created"/></th>
                            <th class="right"><fmt:message key="quotes.col.total"/></th>
                            <th><fmt:message key="quotes.col.status"/></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="x" items="${result.items}">
                            <tr>
                                <td><a class="mono u" href="${ctx}/admin/quotes/view?id=${x.id}"><c:out value="${x.code}"/></a></td>
                                <td class="wrap-cell"><c:out value="${x.companyName}"/></td>
                                <td><c:out value="${x.contactName}"/><br><span class="muted mono"><c:out value="${x.phone}"/></span></td>
                                <td><fmt:message key="appt.space.${x.spaceGroup}"/></td>
                                <td class="mono"><c:out value="${x.createdAtText}"/></td>
                                <td class="right num"><c:choose><c:when test="${empty x.quotedTotal}"><span class="muted">—</span></c:when><c:otherwise><fmt:formatNumber value="${x.quotedTotal}" maxFractionDigits="0"/> ₫</c:otherwise></c:choose></td>
                                <td><span class="st ${x.displayStatus == 'NEW' ? 'warning' : x.displayStatus == 'ACCEPTED' or x.displayStatus == 'CONVERTED' ? 'good' : x.displayStatus == 'REJECTED' ? 'critical' : x.displayStatus == 'EXPIRED' ? '' : 'info'}"><fmt:message key="quotes.status.${x.displayStatus}"/></span></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty result.items}">
                            <tr><td colspan="7"><div class="empty"><b><fmt:message key="quotes.admin.empty"/></b></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>

                <c:url var="baseUrl" value="/admin/quotes">
                    <c:param name="q" value="${q}"/>
                    <c:param name="status" value="${status}"/>
                </c:url>
                <%@ include file="/WEB-INF/views/admin/_pager.jspf" %>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
