<%-- Danh sách đơn hàng (F6 – Nguyễn Sĩ Minh Nhật). STAFF và ADMIN xem, mở chi tiết để đổi trạng thái. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/inventory.css" rel="stylesheet">
    <title><fmt:message key="order.admin.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="common.orders" var="crumb"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div><h1><fmt:message key="common.orders"/></h1><p><fmt:message key="order.admin.intro"/></p></div>
            </div>

            <div class="card">
                <nav class="tabs" aria-label="<fmt:message key='users.quickFilters'/>">
                    <a class="tab ${empty statusFilter ? 'on' : ''}" href="${ctx}/admin/orders"><fmt:message key="users.all"/><span class="c">${counts.ALL}</span></a>
                    <c:forEach var="st" items="${['PENDING','CONFIRMED','SHIPPING','DELIVERED','RETURN_REQUESTED','RETURNED','CANCELLED']}">
                        <a class="tab ${statusFilter == st ? 'on' : ''}" href="${ctx}/admin/orders?status=${st}"><fmt:message key="order.status.${st}"/><span class="c">${empty counts[st] ? 0 : counts[st]}</span></a>
                    </c:forEach>
                </nav>

                <form class="toolbar" method="get" action="${ctx}/admin/orders" role="search">
                    <c:if test="${not empty statusFilter}"><input type="hidden" name="status" value="<c:out value='${statusFilter}'/>"></c:if>
                    <label class="tsearch"><svg class="ic"><use href="#i-search"/></svg>
                        <span class="sr-only"><fmt:message key="order.admin.search"/></span>
                        <input type="search" name="q" maxlength="100" placeholder="<fmt:message key='order.admin.searchPlaceholder'/>" value="<c:out value='${q}'/>">
                    </label>
                    <button type="submit" class="btn"><svg class="ic"><use href="#i-filter"/></svg><fmt:message key="users.filter"/></button>
                    <c:if test="${not empty q}"><a class="btn ghost" href="${ctx}/admin/orders${empty statusFilter ? '' : '?status='.concat(statusFilter)}"><fmt:message key="users.clearFilters"/></a></c:if>
                    <span class="sp"></span>
                    <span class="muted hide-s"><fmt:message key="users.resultCount"><fmt:param value="${result.total}"/></fmt:message></span>
                </form>

                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead>
                        <tr>
                            <th><fmt:message key="order.code"/></th>
                            <th><fmt:message key="order.customer"/></th>
                            <th><fmt:message key="order.province"/></th>
                            <th class="right"><fmt:message key="order.total"/></th>
                            <th><fmt:message key="order.payment"/></th>
                            <th><fmt:message key="common.status"/></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="o" items="${result.items}">
                            <c:set var="stValue" value="${o.status}"/>
                            <%@ include file="/WEB-INF/views/admin/orders/_statusClass.jspf" %>
                            <tr>
                                <td><b class="mono"><a href="${ctx}/admin/orders/view?id=${o.id}"><c:out value="${o.code}"/></a></b><span class="inv-sub"><c:out value="${o.createdAtText}"/></span></td>
                                <td><c:out value="${o.receiverName}"/><span class="inv-sub mono"><c:out value="${o.receiverPhone}"/></span></td>
                                <td><c:out value="${o.province}"/></td>
                                <td class="right num"><fmt:formatNumber value="${o.total}" maxFractionDigits="0"/> ₫</td>
                                <td><fmt:message key="order.method.${o.paymentMethod}"/></td>
                                <td><span class="st ${stCls}"><fmt:message key="order.status.${o.status}"/></span></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty result.items}">
                            <tr><td colspan="6"><div class="empty"><b><fmt:message key="order.admin.empty"/></b><span class="muted"><fmt:message key="order.admin.emptyNote"/></span></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>

                <c:url var="baseUrl" value="/admin/orders">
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
