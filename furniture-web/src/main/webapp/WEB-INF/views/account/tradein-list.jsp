<%-- Thu cũ của tôi (F13 – Phạm Nhựt Gia Huy). Danh sách lấy theo mã người dùng trong SESSION, mới nhất trước. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <link href="${ctx}/assets/css/review.css" rel="stylesheet">
    <link href="${ctx}/assets/css/warranty.css" rel="stylesheet">
    <link href="${ctx}/assets/css/tradein.css?v=1" rel="stylesheet">
    <title><fmt:message key="tradein.mine.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap account">
    <%@ include file="/WEB-INF/views/account/_nav.jspf" %>

    <section class="acc-main">
        <div class="acc-head acc-head-row">
            <h1><fmt:message key="tradein.mine.title"/></h1>
            <a class="btn btn-ink" href="${ctx}/account/trade-ins/new"><fmt:message key="tradein.cta"/></a>
        </div>

        <%@ include file="/WEB-INF/views/common/flash.jspf" %>

        <c:choose>
            <c:when test="${empty result.items}">
                <div class="acc-empty">
                    <b><fmt:message key="tradein.mine.empty"/></b>
                    <a href="${ctx}/account/trade-ins/new" class="btn btn-ink"><fmt:message key="tradein.cta"/></a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="ord-list">
                    <c:forEach var="r" items="${result.items}">
                        <article class="ord-card">
                            <div class="ord-top">
                                <a class="mono u" href="${ctx}/account/trade-ins/view?id=${r.id}"><c:out value="${r.code}"/></a>
                                <c:set var="st" value="${r.status}"/>
                                <span class="ord-flags"><%@ include file="/WEB-INF/views/tradein/_status.jspf" %></span>
                            </div>
                            <div class="ord-meta">
                                <span><fmt:message key="tradein.col.type"/>&#32;<b><c:choose><c:when test="${not empty r.finalType}"><c:out value="${r.finalType.name}"/></c:when><c:when test="${not empty r.type}"><c:out value="${r.type.name}"/></c:when><c:otherwise><fmt:message key="tradein.admin.unclassified"/></c:otherwise></c:choose></b></span>
                                <span><fmt:message key="tradein.col.price"/>&#32;<b><c:choose><c:when test="${not empty r.shownPrice}"><fmt:formatNumber value="${r.shownPrice}" maxFractionDigits="0"/> ₫</c:when><c:otherwise>—</c:otherwise></c:choose></b></span>
                                <c:if test="${not empty r.coupon}"><span><fmt:message key="tradein.view.coupon"/>&#32;<b class="mono"><c:out value="${r.coupon.code}"/></b></span></c:if>
                                <span><fmt:message key="tradein.col.created"/>&#32;<b><c:out value="${r.createdAtText}"/></b></span>
                            </div>
                            <a class="u small" href="${ctx}/account/trade-ins/view?id=${r.id}"><fmt:message key="account.orders.detail"/></a>
                        </article>
                    </c:forEach>
                </div>
                <c:if test="${result.totalPages > 1}">
                    <nav class="shop-pager" aria-label="<fmt:message key='account.orders.pages'/>" style="display:flex;gap:6px;margin-top:20px">
                        <c:forEach var="i" begin="1" end="${result.totalPages}">
                            <c:choose>
                                <c:when test="${i == result.page}"><span class="btn btn-ink" style="height:38px">${i}</span></c:when>
                                <c:otherwise><a class="btn btn-line" style="height:38px" href="${ctx}/account/trade-ins?page=${i}">${i}</a></c:otherwise>
                            </c:choose>
                        </c:forEach>
                    </nav>
                </c:if>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
<script src="${ctx}/assets/js/tradein.js?v=1"></script>
</body>
</html>
