<%-- Danh sách hợp đồng thuê (cho thuê nội thất – Nguyễn Sĩ Minh Nhật). STAFF và ADMIN lập, xử lý hợp đồng. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/inventory.css" rel="stylesheet">
    <title><fmt:message key="rental.admin.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="nav.rentals" var="crumb"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div><h1><fmt:message key="nav.rentals"/></h1><p><fmt:message key="rental.admin.intro"/></p></div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/admin/rentals/items"><svg class="ic"><use href="#i-sofa"/></svg><fmt:message key="rental.items.title"/></a>
                    <a class="btn pri" href="${ctx}/admin/rentals/new"><svg class="ic"><use href="#i-plus"/></svg><fmt:message key="rental.admin.add"/></a>
                </div>
            </div>

            <div class="card">
                <nav class="tabs" aria-label="<fmt:message key='users.quickFilters'/>">
                    <a class="tab ${empty statusFilter ? 'on' : ''}" href="${ctx}/admin/rentals"><fmt:message key="users.all"/><span class="c">${counts.ALL}</span></a>
                    <c:forEach var="st" items="${['PENDING','CONFIRMED','RENTING','OVERDUE','RETURNING','RETURNED','CANCELLED']}">
                        <a class="tab ${statusFilter == st ? 'on' : ''}" href="${ctx}/admin/rentals?status=${st}"><fmt:message key="rental.status.${st}"/><span class="c">${empty counts[st] ? 0 : counts[st]}</span></a>
                    </c:forEach>
                </nav>

                <form class="toolbar" method="get" action="${ctx}/admin/rentals" role="search">
                    <c:if test="${not empty statusFilter}"><input type="hidden" name="status" value="<c:out value='${statusFilter}'/>"></c:if>
                    <label class="tsearch"><svg class="ic"><use href="#i-search"/></svg>
                        <span class="sr-only"><fmt:message key="order.admin.search"/></span>
                        <input type="search" name="q" maxlength="100" placeholder="<fmt:message key='rental.admin.searchPlaceholder'/>" value="<c:out value='${q}'/>">
                    </label>
                    <button type="submit" class="btn"><svg class="ic"><use href="#i-filter"/></svg><fmt:message key="users.filter"/></button>
                    <c:if test="${not empty q}"><a class="btn ghost" href="${ctx}/admin/rentals${empty statusFilter ? '' : '?status='.concat(statusFilter)}"><fmt:message key="users.clearFilters"/></a></c:if>
                    <span class="sp"></span>
                    <span class="muted hide-s"><fmt:message key="users.resultCount"><fmt:param value="${result.total}"/></fmt:message></span>
                </form>

                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead>
                        <tr>
                            <th><fmt:message key="rental.code"/></th>
                            <th><fmt:message key="order.customer"/></th>
                            <th><fmt:message key="rental.period"/></th>
                            <th class="right"><fmt:message key="order.total"/></th>
                            <th><fmt:message key="common.status"/></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="r" items="${result.items}">
                            <c:set var="stValue" value="${r.status}"/>
                            <%@ include file="/WEB-INF/views/admin/orders/_statusClass.jspf" %>
                            <tr>
                                <td><b class="mono"><a href="${ctx}/admin/rentals/view?id=${r.id}"><c:out value="${r.code}"/></a></b><span class="inv-sub"><c:out value="${r.createdAtText}"/></span></td>
                                <td><c:out value="${r.receiverName}"/><span class="inv-sub mono"><c:out value="${r.receiverPhone}"/></span></td>
                                <td class="num"><c:out value="${r.startDateText}"/> → <c:out value="${r.endDateText}"/><span class="inv-sub"><fmt:message key="rental.monthsCount"><fmt:param value="${r.months}"/></fmt:message></span></td>
                                <td class="right num"><fmt:formatNumber value="${r.total}" maxFractionDigits="0"/> ₫</td>
                                <td><span class="st ${stCls}"><fmt:message key="rental.status.${r.status}"/></span>
                                    <c:if test="${r.overdue}"><span class="st critical"><fmt:message key="rental.status.OVERDUE"/></span></c:if></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty result.items}">
                            <tr><td colspan="5"><div class="empty"><b><fmt:message key="rental.admin.empty"/></b><a class="u" href="${ctx}/admin/rentals/new" style="color:var(--accent-ink)"><fmt:message key="rental.admin.add"/></a></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>

                <c:url var="baseUrl" value="/admin/rentals">
                    <c:param name="q" value="${q}"/>
                    <c:param name="status" value="${statusFilter}"/>
                </c:url>
                <%@ include file="/WEB-INF/views/admin/_pager.jspf" %>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
