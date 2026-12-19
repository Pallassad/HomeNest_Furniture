<%-- Trang Sản phẩm của khách (F2, UC04 – Nguyễn Văn Đăng). Không cần đăng nhập.
     Lọc bằng form GET: từ khóa, danh mục (gồm danh mục con), không gian, phong cách, khoảng giá, sắp xếp. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/catalog.css" rel="stylesheet">
    <title><fmt:message key="shop.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/illustrations.jspf" %>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<div class="hn-band">
    <div class="hn-band-in">
        <nav class="hn-crumb" aria-label="breadcrumb"><a href="${ctx}/"><fmt:message key="common.homeCrumb"/></a> / <span><fmt:message key="common.products"/></span></nav>
        <h1><fmt:message key="shop.title.all"/></h1>
        <p class="lead"><fmt:message key="shop.lead"/> <span class="grey">· <fmt:message key="shop.resultCount"><fmt:param value="${result.total}"/></fmt:message></span></p>
        <a href="${ctx}/showrooms" class="btn btn-line"><fmt:message key="shop.seeInShowroom"/></a>
    </div>
</div>

<main class="wrap shop">
    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <div class="shop-layout">
        <form class="shop-filter" method="get" action="${ctx}/products" role="search">
            <div class="field">
                <label for="q"><fmt:message key="header.search"/></label>
                <input class="input" type="search" id="q" name="q" maxlength="100" placeholder="<fmt:message key='shop.searchPlaceholder'/>" value="<c:out value='${filter.keyword}'/>">
            </div>
            <div class="field">
                <label for="categoryId"><fmt:message key="product.category"/></label>
                <select class="input" id="categoryId" name="categoryId">
                    <option value=""><fmt:message key="product.admin.allCategories"/></option>
                    <c:forEach var="r" items="${categories}">
                        <c:if test="${r.active}">
                            <option value="${r.id}" ${filter.categoryId == r.id ? 'selected' : ''}><c:out value="${r.name}"/></option>
                            <c:forEach var="ch" items="${r.children}">
                                <c:if test="${ch.active}"><option value="${ch.id}" ${filter.categoryId == ch.id ? 'selected' : ''}>&#160;&#160;└ <c:out value="${ch.name}"/></option></c:if>
                            </c:forEach>
                        </c:if>
                    </c:forEach>
                </select>
            </div>
            <div class="field">
                <label for="spaceId"><fmt:message key="common.spaces"/></label>
                <select class="input" id="spaceId" name="spaceId">
                    <option value=""><fmt:message key="shop.allSpaces"/></option>
                    <c:forEach var="s" items="${spaces}"><option value="${s.id}" ${filter.spaceId == s.id ? 'selected' : ''}><c:out value="${s.name}"/></option></c:forEach>
                </select>
            </div>
            <c:if test="${not empty styles}">
                <div class="field">
                    <label for="style"><fmt:message key="product.form.style"/></label>
                    <select class="input" id="style" name="style">
                        <option value=""><fmt:message key="shop.allStyles"/></option>
                        <c:forEach var="st" items="${styles}"><option value="<c:out value='${st}'/>" ${filter.style == st ? 'selected' : ''}><c:out value="${st}"/></option></c:forEach>
                    </select>
                </div>
            </c:if>
            <div class="field">
                <label for="minPrice"><fmt:message key="shop.priceRange"/></label>
                <div class="shop-range">
                    <input class="input" type="text" inputmode="numeric" id="minPrice" name="minPrice" placeholder="<fmt:message key='shop.priceFrom'/>" aria-label="<fmt:message key='shop.priceFrom'/>" value="<c:out value='${filter.minPrice}'/>">
                    <input class="input" type="text" inputmode="numeric" name="maxPrice" placeholder="<fmt:message key='shop.priceTo'/>" aria-label="<fmt:message key='shop.priceTo'/>" value="<c:out value='${filter.maxPrice}'/>">
                </div>
            </div>
            <div class="field">
                <label for="sort"><fmt:message key="shop.sort"/></label>
                <select class="input" id="sort" name="sort">
                    <option value="new"><fmt:message key="shop.sort.new"/></option>
                    <option value="name" ${filter.sort == 'name' ? 'selected' : ''}><fmt:message key="shop.sort.name"/></option>
                </select>
            </div>
            <button type="submit" class="btn btn-ink btn-block"><fmt:message key="users.filter"/></button>
            <c:if test="${filter.active}"><a class="u small" href="${ctx}/products"><fmt:message key="users.clearFilters"/></a></c:if>
            <div class="shop-ai"><b><fmt:message key="shop.aiTitle"/></b><p><fmt:message key="shop.aiText"/></p><a class="hn-gold" href="${ctx}/account/advisor/new"><fmt:message key="shop.aiBtn"/></a></div>
        </form>

        <section>
            <c:choose>
                <c:when test="${empty result.items}">
                    <div class="acc-empty">
                        <b><fmt:message key="shop.empty"/></b>
                        <p class="grey"><fmt:message key="shop.emptyHint"/></p>
                        <a href="${ctx}/products" class="btn btn-ink"><fmt:message key="home.allProducts"/></a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="products shop-grid">
                        <c:forEach var="p" items="${result.items}"><%@ include file="_card.jspf" %></c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>

            <c:if test="${result.totalPages > 1}">
                <c:url var="baseUrl" value="/products">
                    <c:param name="q" value="${filter.keyword}"/>
                    <c:param name="categoryId" value="${filter.categoryId}"/>
                    <c:param name="spaceId" value="${filter.spaceId}"/>
                    <c:param name="style" value="${filter.style}"/>
                    <c:param name="minPrice" value="${filter.minPrice}"/>
                    <c:param name="maxPrice" value="${filter.maxPrice}"/>
                    <c:param name="sort" value="${filter.sort}"/>
                </c:url>
                <nav class="shop-pager" aria-label="<fmt:message key='users.pagination'/>">
                    <c:forEach var="pg" begin="1" end="${result.totalPages}">
                        <c:choose>
                            <c:when test="${pg == result.page}"><span class="on" aria-current="page">${pg}</span></c:when>
                            <c:otherwise><a href="${baseUrl}&amp;page=${pg}">${pg}</a></c:otherwise>
                        </c:choose>
                    </c:forEach>
                </nav>
            </c:if>
        </section>
    </div>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
