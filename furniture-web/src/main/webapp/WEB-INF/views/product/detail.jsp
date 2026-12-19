<%-- Chi tiết sản phẩm cho khách (F2 – Nguyễn Văn Đăng). @nhat 15/12: nút Yêu thích (_fav.jspf, F6) cạnh nút Thêm vào giỏ. Chỉ hiện biến thể đang bán.
     Chọn biến thể thì product.js đổi giá, SKU, kích thước, tình trạng kho. @nhat 08/12: nút Thêm vào giỏ gửi form #pdCart tới /cart/add (F6); khối Thuê theo tháng (rentals) dẫn tới /account/rentals/new. @vy 12/12: dòng điểm đánh giá dưới tên + khối _reviews.jspf (F10); nút Viết đánh giá (pendingItem) nằm trong _reviews.jspf. @vy 13/12: sao làm tròn xuống (substringBefore, không +0.5), điểm 1 số lẻ bên cạnh. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/catalog.css" rel="stylesheet">
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <link href="${ctx}/assets/css/review.css" rel="stylesheet">
    <title><c:out value="${product.name}"/> · Homenest</title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/illustrations.jspf" %>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap shop">
    <%@ include file="/WEB-INF/views/common/flash.jspf" %>
    <nav class="pd-crumb small grey" aria-label="<fmt:message key='topbar.breadcrumb'/>">
        <a class="u" href="${ctx}/"><fmt:message key="common.homeCrumb"/></a> /
        <a class="u" href="${ctx}/products"><fmt:message key="common.products"/></a>
        <c:if test="${not empty product.category.parent}"> / <a class="u" href="${ctx}/products?categoryId=${product.category.parent.id}"><c:out value="${product.category.parent.name}"/></a></c:if>
        / <a class="u" href="${ctx}/products?categoryId=${product.category.id}"><c:out value="${product.category.name}"/></a>
    </nav>

    <div class="pd">
        <%-- ===== Ảnh ===== --%>
        <div class="pd-gallery">
            <div class="pd-main">
                <c:choose>
                    <c:when test="${not empty product.primaryImageUrl}"><img id="pdMain" src="${fn:startsWith(product.primaryImageUrl, '/') ? ctx : ''}<c:out value='${product.primaryImageUrl}'/>" alt="<c:out value='${product.name}'/>"></c:when>
                    <c:otherwise><svg aria-hidden="true"><use href="#chair" style="--c1:#c9c3b6;--c2:#a89f8d"/></svg></c:otherwise>
                </c:choose>
            </div>
            <c:if test="${fn:length(product.images) > 1}">
                <div class="pd-thumbs">
                    <c:forEach var="img" items="${product.images}">
                        <c:set var="src" value="${fn:startsWith(img.url, '/') ? ctx : ''}${img.url}"/>
                        <button type="button" data-img="<c:out value='${src}'/>" aria-label="<fmt:message key='shop.viewImage'/>" class="${img.url == product.primaryImageUrl ? 'on' : ''}"><img src="<c:out value='${src}'/>" alt="" loading="lazy"></button>
                    </c:forEach>
                </div>
            </c:if>
        </div>

        <%-- ===== Thông tin, biến thể ===== --%>
        <div class="pd-info">
            <c:if test="${not empty product.brand}"><div class="hn-kick"><c:out value="${product.brand.name}"/></div></c:if>
            <h1><c:out value="${product.name}"/></h1>
            <c:if test="${rating.count > 0}">
                <p class="rv-line"><c:set var="starsValue" value="${fn:substringBefore(rating.average += '.', '.')}"/><%@ include file="/WEB-INF/views/common/_stars.jspf" %>
                    <b><fmt:formatNumber value="${rating.average}" maxFractionDigits="1" minFractionDigits="1"/></b>
                    · <a class="u" href="#reviews"><fmt:message key="reviews.count"><fmt:param value="${rating.count}"/></fmt:message></a></p>
            </c:if>
            <c:set var="first" value="${null}"/>
            <c:forEach var="v" items="${product.variants}">
                <c:if test="${v.active and (empty first or (first.stock == 0 and v.stock > 0))}"><c:set var="first" value="${v}"/></c:if>
            </c:forEach>
            <div class="pd-price" id="pdPrice"><fmt:formatNumber value="${first.price}" maxFractionDigits="0"/> ₫</div>

            <fieldset class="pd-variants">
                <legend><fmt:message key="shop.chooseVariant"/></legend>
                <c:forEach var="v" items="${product.variants}">
                    <c:if test="${v.active}">
                        <fmt:formatNumber var="vPrice" value="${v.price}" maxFractionDigits="0"/>
                        <label class="pd-opt">
                            <input type="radio" name="variant" form="pdCart" value="${v.id}" ${v.id == first.id ? 'checked' : ''}
                                   data-price="${vPrice} ₫" data-sku="<c:out value='${v.sku}'/>" data-stock="${v.stock}"
                                   data-dims="<c:out value='${v.dimensions}'/>"
                                   data-length="${v.lengthCm}" data-width="${v.widthCm}" data-height="${v.heightCm}">
                            <span><c:out value="${empty v.label ? v.sku : v.label}"/></span>
                        </label>
                    </c:if>
                </c:forEach>
            </fieldset>

            <p class="pd-stock" id="pdStock" data-in="<fmt:message key='shop.inStock'/>" data-out="<fmt:message key='shop.outOfStock'/>">
                <fmt:message key="${first.stock > 0 ? 'shop.inStock' : 'shop.outOfStock'}"/>
            </p>

            <div class="pd-actions">
                <form id="pdCart" action="${ctx}/cart/add" method="post" class="pd-cart">
                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                    <input type="hidden" name="back" value="/products/<c:out value='${product.slug}'/>">
                    <label class="sr-only" for="pdQty"><fmt:message key="cart.qty"/></label>
                    <input type="number" id="pdQty" name="qty" value="1" min="1" max="99" class="input pd-qty">
                    <button type="submit" class="btn btn-ink"><fmt:message key="home.addCart"/></button>
                </form>
                <c:set var="favId" value="${product.id}"/><c:set var="favBig" value="${true}"/>
                <%@ include file="/WEB-INF/views/product/_fav.jspf" %>
                <a class="btn btn-line" href="${ctx}/appointments/new"><fmt:message key="shop.bookVisit"/></a>
            </div>

            <div class="pd-usp">
                <div><b><fmt:message key="home.usp.delivery"/></b><span><fmt:message key="home.usp.deliveryDesc"/></span></div>
                <div><b><fmt:message key="home.usp.warranty"/></b><span><fmt:message key="home.usp.warrantyDesc"/></span></div>
                <div><b><fmt:message key="tradein.nav"/></b><span><fmt:message key="home2.svcTradeInD"/></span></div>
                <div><b><fmt:message key="home.usp.returns"/></b><span><fmt:message key="home.usp.returnsDesc"/></span></div>
            </div>

            <c:if test="${not empty rentals}">
                <section class="pd-rent">
                    <h2><fmt:message key="rental.pd.heading"/></h2>
                    <p class="small grey" style="margin:0"><fmt:message key="rental.pd.lead"/></p>
                    <c:forEach var="r" items="${rentals}">
                        <fmt:formatNumber var="dep" value="${r.deposit}" maxFractionDigits="0"/>
                        <div class="pd-rent-row">
                            <div>
                                <b><c:out value="${empty r.variant.label ? r.variant.sku : r.variant.label}"/></b>
                                <div class="small"><fmt:formatNumber value="${r.monthlyPrice}" maxFractionDigits="0"/> ₫ <fmt:message key="rental.perMonth"/></div>
                                <div class="small grey"><fmt:message key="rental.depositShort"><fmt:param value="${dep}"/></fmt:message> · <fmt:message key="rental.minShort"><fmt:param value="${r.minMonths}"/></fmt:message></div>
                            </div>
                            <c:choose>
                                <c:when test="${r.availableQty > 0}"><a class="btn btn-line" href="${ctx}/account/rentals/new?rv=${r.id}"><fmt:message key="rental.rentNow"/></a></c:when>
                                <c:otherwise><span class="small grey"><fmt:message key="rental.none"/></span></c:otherwise>
                            </c:choose>
                        </div>
                    </c:forEach>
                </section>
            </c:if>

            <dl class="pd-facts">
                <div><dt>SKU</dt><dd id="pdSku"><c:out value="${first.sku}"/></dd></div>
                <div><dt><fmt:message key="product.variant.dimensions"/></dt><dd id="pdDims"><c:out value="${empty first.dimensions ? '—' : first.dimensions}"/></dd></div>
                <c:if test="${not empty product.style}"><div><dt><fmt:message key="product.form.style"/></dt><dd><c:out value="${product.style}"/></dd></div></c:if>
                <div><dt><fmt:message key="shop.warranty"/></dt><dd><c:choose><c:when test="${product.warrantyMonths == 0}"><fmt:message key="shop.noWarranty"/></c:when><c:otherwise><fmt:message key="shop.warrantyMonths"><fmt:param value="${product.warrantyMonths}"/></fmt:message></c:otherwise></c:choose></dd></div>
                <c:if test="${not empty product.spaces}">
                    <div><dt><fmt:message key="common.spaces"/></dt><dd><c:forEach var="sp" items="${product.spaces}" varStatus="st"><a class="u" href="${ctx}/products?spaceId=${sp.id}"><c:out value="${sp.name}"/></a><c:if test="${not st.last}">, </c:if></c:forEach></dd></div>
                </c:if>
            </dl>

            <c:if test="${not empty product.description}">
                <h2 class="pd-h"><fmt:message key="product.form.description"/></h2>
                <div class="pd-desc"><c:out value="${product.description}"/></div>
            </c:if>
        </div>
    </div>

    <%@ include file="_reviews.jspf" %>

    <c:if test="${not empty related}">
        <section class="sec">
            <div class="sec-head"><h2><fmt:message key="shop.related"/></h2><a class="u" href="${ctx}/products?categoryId=${product.category.id}"><fmt:message key="home.viewAll"/></a></div>
            <div class="products">
                <c:forEach var="p" items="${related}"><%@ include file="_card.jspf" %></c:forEach>
            </div>
        </section>
    </c:if>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
<script src="${ctx}/assets/js/product.js"></script>
</body>
</html>
