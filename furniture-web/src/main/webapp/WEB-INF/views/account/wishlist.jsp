<%-- Sản phẩm yêu thích của tôi (F6 – Nguyễn Sĩ Minh Nhật, 15/12). Danh sách theo mã người dùng trong SESSION, mới thích trước.
     Mỗi dòng: chọn phiên bản rồi Thêm vào giỏ (POST /cart/add, quay lại trang này), hoặc Bỏ thích. Sản phẩm đã ngừng bán vẫn hiện để khách tự bỏ. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <title><fmt:message key="wishlist.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap account">
    <%@ include file="/WEB-INF/views/account/_nav.jspf" %>

    <section class="acc-main">
        <div class="acc-head acc-head-row">
            <div>
                <h1><fmt:message key="wishlist.nav"/></h1>
                <p class="grey"><fmt:message key="wishlist.lead"/><c:if test="${not empty items}">&#32;<fmt:message key="wishlist.count"><fmt:param value="${fn:length(items)}"/></fmt:message></c:if></p>
            </div>
            <a href="${ctx}/products" class="btn btn-line"><fmt:message key="wishlist.browse"/></a>
        </div>

        <%@ include file="/WEB-INF/views/common/flash.jspf" %>

        <c:choose>
            <c:when test="${empty items}">
                <div class="acc-empty">
                    <b><fmt:message key="wishlist.empty"/></b>
                    <p class="grey"><fmt:message key="wishlist.emptyHint"/></p>
                    <a href="${ctx}/products" class="btn btn-ink"><fmt:message key="wishlist.browse"/></a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="cart-lines">
                    <c:forEach var="p" items="${items}">
                        <c:set var="onSale" value="${p.active and p.category.status == 'ACTIVE' and not empty p.minPrice}"/>
                        <c:set var="inStock" value="${false}"/>
                        <c:forEach var="v" items="${p.variants}"><c:if test="${v.active and v.stock > 0}"><c:set var="inStock" value="${true}"/></c:if></c:forEach>
                        <article class="cart-line wish-line ${onSale ? '' : 'bad'}">
                            <a class="cart-thumb" href="${ctx}/products/<c:out value='${p.slug}'/>" aria-hidden="true" tabindex="-1">
                                <c:if test="${not empty p.primaryImageUrl}"><img src="${fn:startsWith(p.primaryImageUrl, '/') ? ctx : ''}<c:out value='${p.primaryImageUrl}'/>" alt=""></c:if>
                            </a>
                            <div>
                                <a class="cart-name" href="${ctx}/products/<c:out value='${p.slug}'/>"><c:out value="${p.name}"/></a>
                                <span class="cart-sub"><c:out value="${p.category.name}"/></span>
                                <c:if test="${onSale}">
                                    <span class="cart-sub"><c:if test="${p.minPrice != p.maxPrice}"><fmt:message key="shop.from"/>&#32;</c:if><fmt:formatNumber value="${p.minPrice}" maxFractionDigits="0"/> ₫</span>
                                </c:if>
                                <c:choose>
                                    <c:when test="${not onSale}"><span class="cart-warn"><fmt:message key="wishlist.unavailable"/></span></c:when>
                                    <c:when test="${not inStock}"><span class="cart-warn"><fmt:message key="wishlist.noStock"/></span></c:when>
                                </c:choose>
                            </div>
                            <div class="cart-right">
                                <c:if test="${onSale and inStock}">
                                    <form action="${ctx}/cart/add" method="post" class="cart-qty wish-add">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="qty" value="1">
                                        <input type="hidden" name="back" value="/account/wishlist">
                                        <label class="sr-only" for="wv${p.id}"><fmt:message key="wishlist.variant"/></label>
                                        <select id="wv${p.id}" name="variantId" class="input">
                                            <c:forEach var="v" items="${p.variants}">
                                                <c:if test="${v.active}">
                                                    <fmt:formatNumber var="vp" value="${v.price}" maxFractionDigits="0"/>
                                                    <option value="${v.id}" ${v.stock > 0 ? '' : 'disabled'}><c:out value="${empty v.label ? v.sku : v.label}"/> · ${vp} ₫<c:if test="${v.stock == 0}"> (<fmt:message key="shop.outOfStock"/>)</c:if></option>
                                                </c:if>
                                            </c:forEach>
                                        </select>
                                        <button type="submit" class="btn btn-ink"><fmt:message key="wishlist.addCart"/></button>
                                    </form>
                                </c:if>
                                <form action="${ctx}/account/wishlist/remove" method="post">
                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                    <input type="hidden" name="productId" value="${p.id}">
                                    <button type="submit" class="cart-del"><fmt:message key="wishlist.remove"/></button>
                                </form>
                            </div>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
