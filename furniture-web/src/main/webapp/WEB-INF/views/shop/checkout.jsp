<%-- Thanh toán (F5, F6, F7 – Nguyễn Sĩ Minh Nhật).
     1 form, 2 nút: "Áp dụng" gửi GET /checkout để tính lại (đổi địa chỉ, nhập mã) mà chưa ghi gì;
     "Đặt hàng" gửi POST /checkout/place. Đổi địa chỉ thì checkout.js tự bấm "Áp dụng".
     VNPAY chỉ chọn được khi server đã cấu hình mã merchant (vnpayReady). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <title><fmt:message key="checkout.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/illustrations.jspf" %>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<c:set var="addrId" value="${empty sum.address ? null : sum.address.id}"/>
<c:set var="canPlace" value="${not empty sum.address and empty shippingError and not sum.hasUnavailable}"/>
<main class="wrap cart-page">
    <h1><fmt:message key="checkout.heading"/></h1>
    <c:set var="stepOn" value="2"/><%@ include file="/WEB-INF/views/shop/_steps.jspf" %>
    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <form action="${ctx}/checkout/place" method="post" class="cart-layout" id="coForm" novalidate>
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <div>
            <section class="co-block">
                <h2><fmt:message key="checkout.address"/></h2>
                <c:choose>
                    <c:when test="${empty addresses}">
                        <p class="grey"><fmt:message key="checkout.noAddress"/></p>
                        <a href="${ctx}/account/addresses/new" class="btn btn-line"><fmt:message key="checkout.addAddress"/></a>
                    </c:when>
                    <c:otherwise>
                        <div class="co-options">
                            <c:forEach var="a" items="${addresses}">
                                <label class="co-opt">
                                    <input type="radio" name="addressId" value="${a.id}" ${a.id == addrId ? 'checked' : ''} data-recalc>
                                    <span><b><c:out value="${a.receiver}"/> · <span class="mono"><c:out value="${a.phone}"/></span></b>
                                        <small><c:out value="${a.fullText}"/></small></span>
                                </label>
                            </c:forEach>
                        </div>
                        <p class="small" style="margin:10px 0 0"><a class="u" href="${ctx}/account/addresses/new"><fmt:message key="checkout.addAddress"/></a></p>
                        <c:if test="${not empty errors.addressId}"><p class="sum-err"><c:out value="${errors.addressId}"/></p></c:if>
                    </c:otherwise>
                </c:choose>
            </section>

            <section class="co-block">
                <h2><fmt:message key="checkout.payment"/></h2>
                <div class="co-options">
                    <label class="co-opt">
                        <input type="radio" name="paymentMethod" value="COD" ${form.paymentMethod != 'VNPAY' ? 'checked' : ''}>
                        <span><b><fmt:message key="order.method.COD"/></b><small><fmt:message key="checkout.codHint"/></small></span>
                    </label>
                    <label class="co-opt ${vnpayReady ? '' : 'off'}">
                        <input type="radio" name="paymentMethod" value="VNPAY" ${form.paymentMethod == 'VNPAY' and vnpayReady ? 'checked' : ''} ${vnpayReady ? '' : 'disabled'}>
                        <span><b>VNPAY</b><small><fmt:message key="${vnpayReady ? 'checkout.vnpayHint' : 'checkout.vnpayOff'}"/></small></span>
                    </label>
                </div>
                <c:if test="${not empty errors.paymentMethod}"><p class="sum-err"><c:out value="${errors.paymentMethod}"/></p></c:if>
            </section>

            <section class="co-block">
                <h2><label for="note"><fmt:message key="checkout.note"/></label></h2>
                <textarea id="note" name="note" rows="3" maxlength="500" class="input ta" style="width:100%" placeholder="<fmt:message key='checkout.notePlaceholder'/>"><c:out value="${form.note}"/></textarea>
                <c:if test="${not empty errors.note}"><p class="sum-err"><c:out value="${errors.note}"/></p></c:if>
            </section>
        </div>

        <aside class="cart-sum">
            <h2><fmt:message key="cart.summary"/></h2>
            <div class="co-items">
                <c:forEach var="it" items="${sum.items}">
                    <div><span><c:out value="${it.variant.product.name}"/> × ${it.qty}<c:if test="${not it.available}">&#32;<b class="sum-err"><fmt:message key="cart.unavailable"/></b></c:if></span>
                        <span><fmt:formatNumber value="${it.lineTotal}" maxFractionDigits="0"/> ₫</span></div>
                </c:forEach>
            </div>

            <div>
                <label for="coupon" class="small"><fmt:message key="checkout.coupon"/></label>
                <div class="co-coupon">
                    <input type="text" id="coupon" name="coupon" maxlength="30" class="input mono" value="<c:out value='${sum.couponCode}'/>">
                    <button type="submit" class="btn btn-line" id="coRecalc" formaction="${ctx}/checkout" formmethod="get"><fmt:message key="checkout.apply"/></button>
                </div>
                <c:if test="${not empty couponError}"><p class="sum-err"><c:out value="${couponError}"/></p></c:if>
            </div>

            <dl class="sum-rows">
                <div><dt><fmt:message key="order.subtotal"/></dt><dd><fmt:formatNumber value="${sum.subtotal}" maxFractionDigits="0"/> ₫</dd></div>
                <c:if test="${sum.discount > 0}">
                    <div><dt><fmt:message key="order.discount"/>&#32;(<span class="mono"><c:out value="${sum.couponCode}"/></span>)</dt><dd>− <fmt:formatNumber value="${sum.discount}" maxFractionDigits="0"/> ₫</dd></div>
                </c:if>
                <div><dt><fmt:message key="order.shippingFee"/></dt><dd><c:choose>
                    <c:when test="${empty sum.address}">—</c:when>
                    <c:when test="${not empty shippingError}">—</c:when>
                    <c:when test="${sum.freeShip}"><fmt:message key="checkout.freeShip"/></c:when>
                    <c:otherwise><fmt:formatNumber value="${sum.shippingFee}" maxFractionDigits="0"/> ₫</c:otherwise>
                </c:choose></dd></div>
                <div class="total"><dt><fmt:message key="order.total"/></dt><dd><fmt:formatNumber value="${sum.total}" maxFractionDigits="0"/> ₫</dd></div>
            </dl>
            <c:if test="${not empty shippingError}"><p class="sum-err"><c:out value="${shippingError}"/></p></c:if>
            <c:if test="${sum.hasUnavailable}"><p class="sum-err"><fmt:message key="cart.blocked"/></p></c:if>
            <button type="submit" class="btn btn-ink btn-block" ${canPlace ? '' : 'disabled'}><fmt:message key="checkout.place"/></button>
            <a href="${ctx}/cart" class="u small"><fmt:message key="checkout.backToCart"/></a>
        </aside>
    </form>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
<script src="${ctx}/assets/js/checkout.js"></script>
</body>
</html>
