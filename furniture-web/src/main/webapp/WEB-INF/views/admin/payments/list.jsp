<%-- Thanh toán (F6 – Nguyễn Sĩ Minh Nhật). Chỉ xem: COD ghi khi đơn giao xong, VNPAY ghi khi khách thanh toán.
     Đổi trạng thái đơn ở /admin/orders. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/inventory.css" rel="stylesheet">
    <title><fmt:message key="payment.admin.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="nav.payments" var="crumb"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="ph">
                <div><h1><fmt:message key="nav.payments"/></h1><p><fmt:message key="payment.admin.intro"/></p></div>
            </div>

            <c:if test="${not vnpayReady}">
                <div class="alert alert-info" role="note"><span><fmt:message key="payment.admin.vnpayOff"/></span></div>
            </c:if>

            <div class="card">
                <nav class="tabs" aria-label="<fmt:message key='users.quickFilters'/>">
                    <a class="tab ${empty statusFilter ? 'on' : ''}" href="${ctx}/admin/payments"><fmt:message key="users.all"/><span class="c">${counts.ALL}</span></a>
                    <c:forEach var="st" items="${['PENDING','SUCCESS','FAILED','REFUNDED']}">
                        <a class="tab ${statusFilter == st ? 'on' : ''}" href="${ctx}/admin/payments?status=${st}"><fmt:message key="payment.status.${st}"/><span class="c">${empty counts[st] ? 0 : counts[st]}</span></a>
                    </c:forEach>
                </nav>

                <form class="toolbar" method="get" action="${ctx}/admin/payments" role="search">
                    <c:if test="${not empty statusFilter}"><input type="hidden" name="status" value="<c:out value='${statusFilter}'/>"></c:if>
                    <label class="tsearch"><svg class="ic"><use href="#i-search"/></svg>
                        <span class="sr-only"><fmt:message key="payment.admin.search"/></span>
                        <input type="search" name="q" maxlength="100" placeholder="<fmt:message key='payment.admin.search'/>" value="<c:out value='${q}'/>">
                    </label>
                    <button type="submit" class="btn"><svg class="ic"><use href="#i-filter"/></svg><fmt:message key="users.filter"/></button>
                    <c:if test="${not empty q}"><a class="btn ghost" href="${ctx}/admin/payments${empty statusFilter ? '' : '?status='.concat(statusFilter)}"><fmt:message key="users.clearFilters"/></a></c:if>
                    <span class="sp"></span>
                    <span class="muted hide-s"><fmt:message key="users.resultCount"><fmt:param value="${result.total}"/></fmt:message></span>
                </form>

                <div class="tbl-wrap">
                    <table class="tbl">
                        <thead>
                        <tr>
                            <th><fmt:message key="order.code"/></th>
                            <th><fmt:message key="payment.method"/></th>
                            <th><fmt:message key="payment.txnRef"/></th>
                            <th class="right"><fmt:message key="payment.amount"/></th>
                            <th><fmt:message key="payment.time"/></th>
                            <th><fmt:message key="common.status"/></th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="p" items="${result.items}">
                            <tr>
                                <td><b class="mono"><a href="${ctx}/admin/orders/view?id=${p.order.id}"><c:out value="${p.order.code}"/></a></b></td>
                                <td><fmt:message key="order.method.${p.method}"/><c:if test="${not empty p.bankCode}"><span class="inv-sub"><c:out value="${p.bankCode}"/></span></c:if></td>
                                <td class="mono"><c:out value="${empty p.txnRef ? '—' : p.txnRef}"/></td>
                                <td class="right num"><fmt:formatNumber value="${p.amount}" maxFractionDigits="0"/> ₫</td>
                                <td class="num"><c:out value="${p.createdAtText}"/><c:if test="${not empty p.paidAt}"><span class="inv-sub"><fmt:message key="payment.paidAt"/>&#32;<c:out value="${p.paidAtText}"/></span></c:if></td>
                                <td><span class="st ${p.status == 'SUCCESS' ? 'good' : p.status == 'PENDING' ? 'warning' : p.status == 'FAILED' ? 'critical' : 'serious'}"><fmt:message key="payment.status.${p.status}"/></span></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty result.items}">
                            <tr><td colspan="6"><div class="empty"><b><fmt:message key="payment.admin.empty"/></b></div></td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>

                <c:url var="baseUrl" value="/admin/payments">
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
