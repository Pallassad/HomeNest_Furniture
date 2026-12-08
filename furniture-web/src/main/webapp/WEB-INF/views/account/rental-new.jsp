<%-- Khách gửi yêu cầu thuê (Nguyễn Sĩ Minh Nhật, 08/12).
     1 form, 2 nút: "Tính lại" gửi GET /account/rentals/new để tính thử tiền (chưa ghi gì);
     "Gửi yêu cầu thuê" gửi POST /account/rentals/new, lập hợp đồng PENDING. Đổi địa chỉ thì rental.js tự bấm "Tính lại". --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <title><fmt:message key="rental.new.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/illustrations.jspf" %>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<c:set var="v" value="${rv.variant}"/>
<main class="wrap cart-page">
    <p class="small"><a class="u" href="${ctx}/rentals">← <fmt:message key="rental.new.back"/></a></p>
    <h1><fmt:message key="rental.new.heading"/></h1>
    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <form action="${ctx}/account/rentals/new" method="post" class="cart-layout" id="rtForm" novalidate>
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <input type="hidden" name="rv" value="${rv.id}">
        <div>
            <section class="co-block">
                <h2><fmt:message key="rental.new.item"/></h2>
                <div class="cart-line">
                    <div class="cart-thumb">
                        <c:choose>
                            <c:when test="${not empty v.product.primaryImageUrl}"><img src="${fn:startsWith(v.product.primaryImageUrl, '/') ? ctx : ''}<c:out value='${v.product.primaryImageUrl}'/>" alt=""></c:when>
                            <c:otherwise><svg aria-hidden="true" width="60" height="60"><use href="#chair" style="--c1:#c9c3b6;--c2:#a89f8d"/></svg></c:otherwise>
                        </c:choose>
                    </div>
                    <div>
                        <a class="cart-name" href="${ctx}/products/${v.product.slug}"><c:out value="${v.product.name}"/></a>
                        <span class="cart-sub"><c:out value="${empty v.label ? v.sku : v.label}"/></span>
                        <fmt:formatNumber var="dep" value="${rv.deposit}" maxFractionDigits="0"/>
                        <span class="cart-sub"><fmt:formatNumber value="${rv.monthlyPrice}" maxFractionDigits="0"/> ₫ <fmt:message key="rental.perMonth"/> · <fmt:message key="rental.depositShort"><fmt:param value="${dep}"/></fmt:message></span>
                    </div>
                    <div class="cart-right">
                        <label for="qty" class="small"><fmt:message key="rental.new.qty"/></label>
                        <input type="number" id="qty" name="qty" min="1" max="${rv.availableQty}" value="<c:out value='${form.qty}'/>" class="input pd-qty" data-recalc>
                        <span class="small grey"><fmt:message key="rental.left"><fmt:param value="${rv.availableQty}"/></fmt:message></span>
                    </div>
                </div>
            </section>

            <section class="co-block">
                <h2><fmt:message key="rental.new.period"/></h2>
                <div class="rent-period">
                    <label><span class="small"><fmt:message key="rental.startDate"/></span>
                        <input type="date" name="startDate" value="<c:out value='${form.startDate}'/>" class="input" data-recalc></label>
                    <label><span class="small"><fmt:message key="rental.months"/></span>
                        <input type="number" name="months" min="${rv.minMonths}" max="36" value="<c:out value='${form.months}'/>" class="input" data-recalc></label>
                </div>
                <p class="small grey" style="margin:8px 0 0"><fmt:message key="rental.new.monthsHint"><fmt:param value="${rv.minMonths}"/></fmt:message></p>
                <c:if test="${not empty errors.startDate}"><p class="sum-err"><c:out value="${errors.startDate}"/></p></c:if>
                <c:if test="${not empty errors.months}"><p class="sum-err"><c:out value="${errors.months}"/></p></c:if>
            </section>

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
                                    <input type="radio" name="addressId" value="${a.id}" ${a.id == form.addressId ? 'checked' : ''} data-recalc>
                                    <span><b><c:out value="${a.receiver}"/> · <span class="mono"><c:out value="${a.phone}"/></span></b>
                                        <small><c:out value="${a.fullText}"/></small></span>
                                </label>
                            </c:forEach>
                        </div>
                        <p class="small" style="margin:10px 0 0"><a class="u" href="${ctx}/account/addresses/new"><fmt:message key="checkout.addAddress"/></a></p>
                        <c:if test="${not empty errors.addressId}"><p class="sum-err"><c:out value="${errors.addressId}"/></p></c:if>
                        <c:if test="${not empty errors.province}"><p class="sum-err"><c:out value="${errors.province}"/></p></c:if>
                    </c:otherwise>
                </c:choose>
            </section>

            <section class="co-block">
                <h2><label for="note"><fmt:message key="checkout.note"/></label></h2>
                <textarea id="note" name="note" rows="3" maxlength="500" class="input ta" style="width:100%" placeholder="<fmt:message key='checkout.notePlaceholder'/>"><c:out value="${form.note}"/></textarea>
                <c:if test="${not empty errors.note}"><p class="sum-err"><c:out value="${errors.note}"/></p></c:if>
            </section>
        </div>

        <aside class="cart-sum">
            <h2><fmt:message key="cart.summary"/></h2>
            <c:choose>
                <c:when test="${not empty quote}">
                    <div class="co-items">
                        <c:forEach var="it" items="${quote.items}">
                            <div><span><c:out value="${it.productName}"/> × ${it.qty}</span>
                                <span><fmt:formatNumber value="${it.lineMonthly}" maxFractionDigits="0"/> ₫ <fmt:message key="rental.perMonth"/></span></div>
                        </c:forEach>
                    </div>
                    <p class="sum-note"><fmt:message key="rental.monthsCount"><fmt:param value="${quote.months}"/></fmt:message>:
                        <c:out value="${quote.startDateText}"/> – <c:out value="${quote.endDateText}"/></p>
                    <dl class="sum-rows">
                        <div><dt><fmt:message key="rental.rentTotal"><fmt:param value="${quote.months}"/></fmt:message></dt><dd><fmt:formatNumber value="${quote.rentTotal}" maxFractionDigits="0"/> ₫</dd></div>
                        <div><dt><fmt:message key="rental.depositTotal"/></dt><dd><fmt:formatNumber value="${quote.depositTotal}" maxFractionDigits="0"/> ₫</dd></div>
                        <div><dt><fmt:message key="order.shippingFee"/></dt><dd><c:choose><c:when test="${quote.shippingFee.signum() == 0}"><fmt:message key="checkout.freeShip"/></c:when><c:otherwise><fmt:formatNumber value="${quote.shippingFee}" maxFractionDigits="0"/> ₫</c:otherwise></c:choose></dd></div>
                        <div class="total"><dt><fmt:message key="rental.payOnDelivery"/></dt><dd><fmt:formatNumber value="${quote.total}" maxFractionDigits="0"/> ₫</dd></div>
                    </dl>
                </c:when>
                <c:when test="${not empty previewError}"><p class="sum-err"><c:out value="${previewError}"/></p></c:when>
            </c:choose>
            <button type="submit" class="btn btn-line" id="rtRecalc" formaction="${ctx}/account/rentals/new" formmethod="get"><fmt:message key="rental.new.recalc"/></button>
            <p class="sum-note"><fmt:message key="rental.new.payNote"/>&#32;<fmt:message key="rental.new.nextNote"/></p>
            <button type="submit" class="btn btn-ink btn-block" ${empty addresses ? 'disabled' : ''}><fmt:message key="rental.new.submit"/></button>
        </aside>
    </form>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
<script src="${ctx}/assets/js/rental.js"></script>
</body>
</html>
