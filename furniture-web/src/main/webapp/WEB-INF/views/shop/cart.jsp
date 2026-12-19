<%-- Giỏ hàng (F6 – Nguyễn Sĩ Minh Nhật). Giá luôn đọc lại từ biến thể, không lưu trong giỏ.
     Món ngừng bán / không đủ hàng được tô đỏ và chặn nút Thanh toán. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <title><fmt:message key="cart.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/illustrations.jspf" %>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap cart-page">
    <h1><fmt:message key="cart.heading"/></h1>
    <c:set var="stepOn" value="1"/><%@ include file="/WEB-INF/views/shop/_steps.jspf" %>
    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <c:choose>
        <c:when test="${empty items}">
            <div class="acc-empty">
                <b><fmt:message key="cart.empty"/></b>
                <p class="grey"><fmt:message key="cart.emptyHint"/></p>
                <a href="${ctx}/products" class="btn btn-ink"><fmt:message key="cart.shop"/></a>
            </div>
        </c:when>
        <c:otherwise>
            <c:set var="subtotal" value="${0}"/>
            <c:set var="blocked" value="${false}"/>
            <div class="cart-layout">
                <div class="cart-lines">
                    <c:forEach var="it" items="${items}">
                        <c:set var="v" value="${it.variant}"/>
                        <c:set var="subtotal" value="${subtotal + it.lineTotal}"/>
                        <c:if test="${not it.available}"><c:set var="blocked" value="${true}"/></c:if>
                        <article class="cart-line ${it.available ? '' : 'bad'}">
                            <a class="cart-thumb" href="${ctx}/products/<c:out value='${v.product.slug}'/>" aria-hidden="true" tabindex="-1">
                                <c:if test="${not empty v.product.primaryImageUrl}"><img src="${fn:startsWith(v.product.primaryImageUrl, '/') ? ctx : ''}<c:out value='${v.product.primaryImageUrl}'/>" alt=""></c:if>
                            </a>
                            <div>
                                <a class="cart-name" href="${ctx}/products/<c:out value='${v.product.slug}'/>"><c:out value="${v.product.name}"/></a>
                                <span class="cart-sub"><c:out value="${empty v.label ? v.sku : v.label}"/></span>
                                <span class="cart-sub"><fmt:formatNumber value="${v.price}" maxFractionDigits="0"/> ₫</span>
                                <c:if test="${not it.available}">
                                    <span class="cart-warn"><c:choose>
                                        <c:when test="${not v.active or not v.product.active}"><fmt:message key="cart.unavailable"/></c:when>
                                        <c:otherwise><fmt:message key="cart.onlyLeft"><fmt:param value="${v.stock}"/></fmt:message></c:otherwise>
                                    </c:choose></span>
                                </c:if>
                            </div>
                            <div class="cart-right">
                                <b><fmt:formatNumber value="${it.lineTotal}" maxFractionDigits="0"/> ₫</b>
                                <form action="${ctx}/cart/update" method="post" class="cart-qty">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="variantId" value="${v.id}">
                                    <label class="sr-only" for="qty${v.id}"><fmt:message key="cart.qty"/></label>
                                    <input type="number" id="qty${v.id}" name="qty" value="${it.qty}" min="1" max="99" class="input">
                                    <button type="submit" class="btn btn-line"><fmt:message key="cart.update"/></button>
                                </form>
                                <form action="${ctx}/cart/remove" method="post">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="variantId" value="${v.id}">
                                    <button type="submit" class="cart-del"><fmt:message key="cart.remove"/></button>
                                </form>
                            </div>
                        </article>
                    </c:forEach>
                </div>

                <aside class="cart-sum">
                    <h2><fmt:message key="cart.summary"/></h2>
                    <dl class="sum-rows">
                        <div class="total"><dt><fmt:message key="order.subtotal"/></dt><dd><fmt:formatNumber value="${subtotal}" maxFractionDigits="0"/> ₫</dd></div>
                    </dl>
                    <p class="sum-note"><fmt:message key="cart.note"/></p>
                    <c:choose>
                        <c:when test="${blocked}">
                            <p class="sum-err"><fmt:message key="cart.blocked"/></p>
                            <button type="button" class="btn btn-ink btn-block" disabled><fmt:message key="cart.checkout"/></button>
                        </c:when>
                        <c:otherwise><a href="${ctx}/checkout" class="btn btn-ink btn-block"><fmt:message key="cart.checkout"/></a></c:otherwise>
                    </c:choose>
                    <a href="${ctx}/products" class="u small"><fmt:message key="cart.continue"/></a>
                </aside>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
