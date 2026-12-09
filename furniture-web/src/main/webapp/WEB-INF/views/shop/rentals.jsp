<%-- Nội thất cho thuê theo tháng (Nguyễn Sĩ Minh Nhật, 08/12). Ai cũng xem được; bấm Thuê thì sang /account/rentals/new (phải đăng nhập). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/catalog.css" rel="stylesheet">
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <title><fmt:message key="rental.shop.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/illustrations.jspf" %>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap cart-page">
    <%@ include file="/WEB-INF/views/common/flash.jspf" %>
    <h1><fmt:message key="rental.shop.heading"/></h1>
    <p class="grey rent-lead"><fmt:message key="rental.shop.lead"/></p>

    <ol class="rent-steps" aria-label="<fmt:message key='rental.shop.howTo'/>">
        <li><b>1</b><fmt:message key="rental.shop.step1"/></li>
        <li><b>2</b><fmt:message key="rental.shop.step2"/></li>
        <li><b>3</b><fmt:message key="rental.shop.step3"/></li>
        <li><b>4</b><fmt:message key="rental.shop.step4"/></li>
    </ol>

    <c:choose>
        <c:when test="${empty items}">
            <p class="grey"><fmt:message key="rental.shop.empty"/></p>
        </c:when>
        <c:otherwise>
            <div class="products">
                <c:forEach var="r" items="${items}">
                    <c:set var="v" value="${r.variant}"/>
                    <c:set var="p" value="${v.product}"/>
                    <article class="product rent-card">
                        <a class="pic" href="${ctx}/products/${p.slug}" aria-label="<fmt:message key='rental.viewProduct'/>">
                            <c:choose>
                                <c:when test="${not empty p.primaryImageUrl}"><img src="${fn:startsWith(p.primaryImageUrl, '/') ? ctx : ''}<c:out value='${p.primaryImageUrl}'/>" alt="<c:out value='${p.name}'/>" loading="lazy"></c:when>
                                <c:otherwise><svg aria-hidden="true"><use href="#chair" style="--c1:#c9c3b6;--c2:#a89f8d"/></svg></c:otherwise>
                            </c:choose>
                            <c:if test="${r.availableQty == 0}"><span class="tag"><fmt:message key="rental.none"/></span></c:if>
                        </a>
                        <div class="name"><a href="${ctx}/products/${p.slug}"><c:out value="${p.name}"/></a></div>
                        <div class="meta"><c:out value="${empty v.label ? v.sku : v.label}"/></div>
                        <div class="price"><fmt:formatNumber value="${r.monthlyPrice}" maxFractionDigits="0"/> ₫ <span class="grey small"><fmt:message key="rental.perMonth"/></span></div>
                        <fmt:formatNumber var="dep" value="${r.deposit}" maxFractionDigits="0"/>
                        <div class="meta"><fmt:message key="rental.depositShort"><fmt:param value="${dep}"/></fmt:message></div>
                        <div class="meta"><fmt:message key="rental.minShort"><fmt:param value="${r.minMonths}"/></fmt:message>
                            · <fmt:message key="rental.left"><fmt:param value="${r.availableQty}"/></fmt:message></div>
                        <c:choose>
                            <c:when test="${r.availableQty > 0}"><a class="btn btn-ink rent-btn" href="${ctx}/account/rentals/new?rv=${r.id}"><fmt:message key="rental.rentNow"/></a></c:when>
                            <c:otherwise><span class="btn btn-line rent-btn off" aria-disabled="true"><fmt:message key="rental.none"/></span></c:otherwise>
                        </c:choose>
                    </article>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
