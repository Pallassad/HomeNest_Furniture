<%-- Chi tiết đơn của tôi (F6, F7 – Nguyễn Sĩ Minh Nhật).
     PENDING: khách hủy (lý do bắt buộc) · DELIVERED trong 7 ngày: yêu cầu trả hàng · đơn VNPAY chưa trả: nút Thanh toán lại.
     12/12 (@vy): nút Viết đánh giá / nhãn Đã đánh giá ngay dưới tên từng món, dải nhắc món chưa đánh giá đầu trang (F10).
     13/12 (@vy): link Yêu cầu bảo hành cạnh từng món đã giao (F12).
     10/12 (@huy): tên / mã người dùng nhập trong fmt:param bọc fn:escapeXml (chống XSS). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <link href="${ctx}/assets/css/review.css" rel="stylesheet">
    <title><c:out value="${order.code}"/> · <fmt:message key="header.myOrders"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<c:set var="st" value="${order.status}"/>
<main class="wrap account">
    <%@ include file="/WEB-INF/views/account/_nav.jspf" %>

    <section class="acc-main">
        <div class="acc-head acc-head-row">
            <div>
                <p class="small"><a class="u" href="${ctx}/account/orders">← <fmt:message key="header.myOrders"/></a></p>
                <h1 class="mono"><c:out value="${order.code}"/></h1>
                <p class="grey"><fmt:message key="order.createdAt"/>&#32;<c:out value="${order.createdAtText}"/></p>
            </div>
        </div>

        <%@ include file="/WEB-INF/views/common/flash.jspf" %>

        <c:if test="${reviewable and pendingCount > 0}">
            <div class="rv-banner" role="status">
                <span><b><fmt:message key="reviews.pending.banner"><fmt:param value="${pendingCount}"/></fmt:message></b></span>
                <a class="btn btn-line rv-btn" href="#item-${firstPendingId}"><span aria-hidden="true">★</span> <fmt:message key="reviews.pending.go"/></a>
            </div>
        </c:if>

        <article class="ord-card ord-${st}">
            <div class="ord-top">
                <b><fmt:message key="common.status"/></b>
                <span class="ord-st"><fmt:message key="order.status.${st}"/></span>
            </div>
            <c:if test="${st != 'CANCELLED'}">
                <ol class="ord-steps" aria-label="<fmt:message key='account.orders.progress'/>">
                    <c:forEach var="step" items="${['PENDING','CONFIRMED','SHIPPING','DELIVERED']}" varStatus="i">
                        <c:set var="reached" value="${i.index == 0 or (i.index == 1 and st != 'PENDING') or (i.index == 2 and (st == 'SHIPPING' or not empty order.deliveredAt)) or (i.index == 3 and not empty order.deliveredAt)}"/>
                        <li class="${reached ? 'done' : ''}"><fmt:message key="order.status.${step}"/></li>
                    </c:forEach>
                </ol>
            </c:if>
            <dl class="acc-facts">
                <div><dt><fmt:message key="order.receiver"/></dt><dd><c:out value="${order.receiverName}"/><br><span class="mono"><c:out value="${order.receiverPhone}"/></span></dd></div>
                <div><dt><fmt:message key="order.address"/></dt><dd><c:out value="${order.shippingAddress}"/></dd></div>
                <div><dt><fmt:message key="order.payment"/></dt><dd><fmt:message key="order.method.${order.paymentMethod}"/>
                    <c:forEach var="p" items="${order.payments}"><c:if test="${p.status == 'SUCCESS' or p.status == 'REFUNDED'}"><br><span class="small"><fmt:message key="payment.status.${p.status}"/></span></c:if></c:forEach>
                    <c:if test="${order.awaitingPayment}"><br><span class="small sum-err"><fmt:message key="account.orders.unpaid"/></span></c:if></dd></div>
                <c:if test="${not empty order.note}"><div><dt><fmt:message key="checkout.note"/></dt><dd><c:out value="${order.note}"/></dd></div></c:if>
                <c:if test="${not empty order.trackingCode}"><div><dt><fmt:message key="order.trackingCode"/></dt><dd class="mono"><c:out value="${order.trackingCode}"/></dd></div></c:if>
                <c:if test="${not empty order.deliveredAt}"><div><dt><fmt:message key="order.deliveredAt"/></dt><dd><c:out value="${order.deliveredAtText}"/></dd></div></c:if>
                <c:if test="${not empty order.cancelReason}"><div><dt><fmt:message key="order.cancelReason"/></dt><dd><c:out value="${order.cancelReason}"/></dd></div></c:if>
                <c:if test="${not empty order.returnReason}"><div><dt><fmt:message key="order.returnReason"/></dt><dd><c:out value="${order.returnReason}"/></dd></div></c:if>
            </dl>

            <div class="ord-items">
                <c:forEach var="it" items="${order.items}">
                    <div class="ord-item" id="item-${it.id}">
                        <span><c:out value="${it.productName}"/> × ${it.qty}<c:if test="${not empty it.variantDesc}"><span class="cart-sub"><c:out value="${it.variantDesc}"/></span></c:if>
                            <c:if test="${reviewable}">
                                <c:set var="rv" value="${reviewed[it.id]}"/>
                                <c:choose>
                                    <c:when test="${not empty rv}">
                                        <span class="rv-under small rv-done"><fmt:message key="reviews.done"/>
                                            <c:set var="starsValue" value="${rv.rating}"/><%@ include file="/WEB-INF/views/common/_stars.jspf" %>
                                            <c:if test="${rv.hidden}"><em class="rv-hidden"><fmt:message key="reviews.hiddenMine"/></em></c:if></span>
                                    </c:when>
                                    <c:otherwise>
                                        <a class="btn btn-line rv-btn rv-under" href="${ctx}/account/reviews/new?item=${it.id}"><span aria-hidden="true">★</span> <fmt:message key="reviews.write"/></a>
                                    </c:otherwise>
                                </c:choose>
                            </c:if>
                            <c:if test="${not empty order.deliveredAt and (st == 'DELIVERED' or st == 'RETURN_REQUESTED')}">
                                <a class="btn btn-line rv-btn rv-under" href="${ctx}/account/warranty/new?item=${it.id}"><fmt:message key="warranty.request"/></a>
                            </c:if></span>
                        <span><fmt:formatNumber value="${it.unitPrice * it.qty}" maxFractionDigits="0"/> ₫</span>
                    </div>
                </c:forEach>
            </div>
            <dl class="sum-rows">
                <div><dt><fmt:message key="order.subtotal"/></dt><dd><fmt:formatNumber value="${order.subtotal}" maxFractionDigits="0"/> ₫</dd></div>
                <c:if test="${order.discount > 0}"><div><dt><fmt:message key="order.discount"/></dt><dd>− <fmt:formatNumber value="${order.discount}" maxFractionDigits="0"/> ₫</dd></div></c:if>
                <div><dt><fmt:message key="order.shippingFee"/></dt><dd><c:choose><c:when test="${order.shippingFee.signum() == 0}"><fmt:message key="checkout.freeShip"/></c:when><c:otherwise><fmt:formatNumber value="${order.shippingFee}" maxFractionDigits="0"/> ₫</c:otherwise></c:choose></dd></div>
                <div class="total"><dt><fmt:message key="order.total"/></dt><dd><fmt:formatNumber value="${order.total}" maxFractionDigits="0"/> ₫</dd></div>
            </dl>

            <c:if test="${order.awaitingPayment or order.cancellable or order.returnable}">
                <div class="ord-acts">
                    <c:if test="${order.awaitingPayment and vnpayReady}">
                        <form action="${ctx}/checkout/pay" method="post" style="margin:0">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="id" value="${order.id}">
                            <button type="submit" class="btn btn-ink"><fmt:message key="account.orders.payNow"/></button>
                        </form>
                    </c:if>
                    <c:if test="${order.cancellable}">
                        <details class="appt-cancel">
                            <summary class="u"><fmt:message key="order.action.cancel"/></summary>
                            <form action="${ctx}/account/orders/cancel" method="post">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="id" value="${order.id}">
                                <label for="cancelReason" class="small"><fmt:message key="order.cancelReason"/></label>
                                <textarea id="cancelReason" name="reason" rows="2" maxlength="500" required class="input ta"></textarea>
                                <button type="submit" class="btn btn-line appt-del"
                                        data-confirm="<fmt:message key='account.orders.confirmCancel'><fmt:param value='${fn:escapeXml(order.code)}'/></fmt:message>"><fmt:message key="order.action.cancel"/></button>
                            </form>
                        </details>
                    </c:if>
                    <c:if test="${order.returnable}">
                        <details class="appt-cancel">
                            <summary class="u"><fmt:message key="account.orders.requestReturn"/></summary>
                            <form action="${ctx}/account/orders/return" method="post">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="id" value="${order.id}">
                                <label for="returnReason" class="small"><fmt:message key="order.returnReason"/></label>
                                <textarea id="returnReason" name="reason" rows="2" maxlength="500" required class="input ta"></textarea>
                                <span class="small grey"><fmt:message key="account.orders.returnHint"/></span>
                                <button type="submit" class="btn btn-line"><fmt:message key="account.orders.requestReturn"/></button>
                            </form>
                        </details>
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
