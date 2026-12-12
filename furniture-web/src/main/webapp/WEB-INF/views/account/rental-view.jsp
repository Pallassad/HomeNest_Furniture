<%-- Chi tiết hợp đồng thuê của tôi (Nguyễn Sĩ Minh Nhật, 08/12).
     PENDING: khách tự hủy (lý do bắt buộc) · RENTING: khách báo trả đồ (RETURNING), nhân viên đến nhận và hoàn cọc.
     10/12 (@huy): tên / mã người dùng nhập trong fmt:param bọc fn:escapeXml (chống XSS). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <title><c:out value="${rental.code}"/> · <fmt:message key="rental.mine.nav"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<c:set var="st" value="${rental.status}"/>
<main class="wrap account">
    <%@ include file="/WEB-INF/views/account/_nav.jspf" %>

    <section class="acc-main">
        <div class="acc-head acc-head-row">
            <div>
                <p class="small"><a class="u" href="${ctx}/account/rentals">← <fmt:message key="rental.mine.nav"/></a></p>
                <h1 class="mono"><c:out value="${rental.code}"/></h1>
                <p class="grey"><fmt:message key="rental.mine.createdAt"/>&#32;<c:out value="${rental.createdAtText}"/></p>
            </div>
        </div>

        <%@ include file="/WEB-INF/views/common/flash.jspf" %>

        <article class="ord-card ord-${rental.overdue ? 'OVERDUE' : st}">
            <div class="ord-top">
                <b><fmt:message key="common.status"/></b>
                <span class="ord-st"><fmt:message key="rental.status.${rental.overdue ? 'OVERDUE' : st}"/></span>
            </div>
            <c:if test="${rental.overdue}"><p class="sum-err"><fmt:message key="rental.mine.overdue"/></p></c:if>
            <c:if test="${st != 'CANCELLED'}">
                <ol class="ord-steps" aria-label="<fmt:message key='rental.mine.progress'/>">
                    <c:forEach var="step" items="${['PENDING','CONFIRMED','RENTING','RETURNING','RETURNED']}" varStatus="i">
                        <c:set var="reached" value="${i.index == 0 or (i.index == 1 and st != 'PENDING') or (i.index == 2 and (st == 'RENTING' or st == 'RETURNING' or st == 'RETURNED')) or (i.index == 3 and (st == 'RETURNING' or st == 'RETURNED')) or (i.index == 4 and st == 'RETURNED')}"/>
                        <li class="${reached ? 'done' : ''}"><fmt:message key="rental.status.${step}"/></li>
                    </c:forEach>
                </ol>
            </c:if>
            <dl class="acc-facts">
                <div><dt><fmt:message key="order.receiver"/></dt><dd><c:out value="${rental.receiverName}"/><br><span class="mono"><c:out value="${rental.receiverPhone}"/></span></dd></div>
                <div><dt><fmt:message key="order.address"/></dt><dd><c:out value="${rental.shippingAddress}"/>, <c:out value="${rental.province}"/></dd></div>
                <div><dt><fmt:message key="rental.period"/></dt><dd><c:out value="${rental.startDateText}"/> – <c:out value="${rental.endDateText}"/>
                    (<fmt:message key="rental.monthsCount"><fmt:param value="${rental.months}"/></fmt:message>)</dd></div>
                <c:if test="${not empty rental.note}"><div><dt><fmt:message key="checkout.note"/></dt><dd><c:out value="${rental.note}"/></dd></div></c:if>
                <c:if test="${not empty rental.deliveredAt}"><div><dt><fmt:message key="order.deliveredAt"/></dt><dd><c:out value="${rental.deliveredAtText}"/></dd></div></c:if>
                <c:if test="${not empty rental.returnedAt}"><div><dt><fmt:message key="rental.returnedAt"/></dt><dd><c:out value="${rental.returnedAtText}"/></dd></div></c:if>
                <c:if test="${not empty rental.cancelReason}"><div><dt><fmt:message key="order.cancelReason"/></dt><dd><c:out value="${rental.cancelReason}"/></dd></div></c:if>
            </dl>

            <div class="ord-items">
                <c:forEach var="it" items="${rental.items}">
                    <div class="ord-item">
                        <span><c:out value="${it.productName}"/> × ${it.qty}<c:if test="${not empty it.variantDesc}"><span class="cart-sub"><c:out value="${it.variantDesc}"/></span></c:if></span>
                        <span><fmt:formatNumber value="${it.lineMonthly}" maxFractionDigits="0"/> ₫ <fmt:message key="rental.perMonth"/></span>
                    </div>
                </c:forEach>
            </div>
            <dl class="sum-rows">
                <div><dt><fmt:message key="rental.rentTotal"><fmt:param value="${rental.months}"/></fmt:message></dt><dd><fmt:formatNumber value="${rental.rentTotal}" maxFractionDigits="0"/> ₫</dd></div>
                <div><dt><fmt:message key="rental.depositTotal"/></dt><dd><fmt:formatNumber value="${rental.depositTotal}" maxFractionDigits="0"/> ₫</dd></div>
                <div><dt><fmt:message key="order.shippingFee"/></dt><dd><c:choose><c:when test="${rental.shippingFee.signum() == 0}"><fmt:message key="checkout.freeShip"/></c:when><c:otherwise><fmt:formatNumber value="${rental.shippingFee}" maxFractionDigits="0"/> ₫</c:otherwise></c:choose></dd></div>
                <div class="total"><dt><fmt:message key="rental.payOnDelivery"/></dt><dd><fmt:formatNumber value="${rental.total}" maxFractionDigits="0"/> ₫</dd></div>
                <c:if test="${st == 'RETURNED'}">
                    <div><dt><fmt:message key="rental.damageFee"/></dt><dd><fmt:formatNumber value="${rental.damageFee}" maxFractionDigits="0"/> ₫</dd></div>
                    <div><dt><fmt:message key="rental.depositRefund"/></dt><dd><fmt:formatNumber value="${rental.depositRefund}" maxFractionDigits="0"/> ₫</dd></div>
                </c:if>
            </dl>

            <c:if test="${st == 'PENDING' or st == 'RENTING'}">
                <div class="ord-acts">
                    <c:if test="${st == 'PENDING'}">
                        <details class="appt-cancel">
                            <summary class="u"><fmt:message key="rental.action.cancel"/></summary>
                            <form action="${ctx}/account/rentals/cancel" method="post">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="id" value="${rental.id}">
                                <label for="cancelReason" class="small"><fmt:message key="order.cancelReason"/></label>
                                <textarea id="cancelReason" name="reason" rows="2" maxlength="500" required class="input ta"></textarea>
                                <button type="submit" class="btn btn-line appt-del"
                                        data-confirm="<fmt:message key='rental.mine.confirmCancel'><fmt:param value='${fn:escapeXml(rental.code)}'/></fmt:message>"><fmt:message key="rental.action.cancel"/></button>
                            </form>
                        </details>
                    </c:if>
                    <c:if test="${st == 'RENTING'}">
                        <form action="${ctx}/account/rentals/return" method="post">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="id" value="${rental.id}">
                            <span class="small grey"><fmt:message key="rental.mine.returnHint"/></span>
                            <button type="submit" class="btn btn-ink"
                                    data-confirm="<fmt:message key='rental.mine.confirmReturn'><fmt:param value='${fn:escapeXml(rental.code)}'/></fmt:message>"><fmt:message key="rental.mine.requestReturn"/></button>
                        </form>
                    </c:if>
                </div>
            </c:if>
        </article>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
