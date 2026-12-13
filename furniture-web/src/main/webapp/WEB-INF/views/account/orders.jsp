<%-- Đơn hàng của tôi (F6 – Nguyễn Sĩ Minh Nhật). Danh sách lấy theo mã người dùng trong SESSION, mới nhất trước.
     12/12 (@vy): nhãn Chờ đánh giá (n) từ pendingReviews, đếm 1 truy vấn cho cả trang (F10). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <link href="${ctx}/assets/css/review.css" rel="stylesheet">
    <title><fmt:message key="account.orders.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap account">
    <%@ include file="/WEB-INF/views/account/_nav.jspf" %>

    <section class="acc-main">
        <div class="acc-head acc-head-row">
            <div>
                <h1><fmt:message key="header.myOrders"/></h1>
                <p class="grey"><fmt:message key="account.orders.lead"/></p>
            </div>
            <a href="${ctx}/cart" class="btn btn-line"><fmt:message key="header.cart"/></a>
        </div>

        <%@ include file="/WEB-INF/views/common/flash.jspf" %>

        <c:choose>
            <c:when test="${empty result.items}">
                <div class="acc-empty">
                    <b><fmt:message key="account.orders.empty"/></b>
                    <p class="grey"><fmt:message key="cart.emptyHint"/></p>
                    <a href="${ctx}/products" class="btn btn-line"><fmt:message key="cart.shop"/></a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="ord-list">
                    <c:forEach var="o" items="${result.items}">
                        <article class="ord-card ord-${o.status}">
                            <div class="ord-top">
                                <a class="mono u" href="${ctx}/account/orders/view?id=${o.id}"><c:out value="${o.code}"/></a>
                                <span class="ord-flags"><span class="ord-st"><fmt:message key="order.status.${o.status}"/></span><c:if test="${pendingReviews[o.id] > 0}"><a class="rv-badge" href="${ctx}/account/orders/view?id=${o.id}"><span aria-hidden="true">★</span> <fmt:message key="reviews.pending.badge"><fmt:param value="${pendingReviews[o.id]}"/></fmt:message></a></c:if></span>
                            </div>
                            <div class="ord-meta">
                                <span><fmt:message key="order.createdAt"/>&#32;<b><c:out value="${o.createdAtText}"/></b></span>
                                <span><fmt:message key="order.total"/>&#32;<b><fmt:formatNumber value="${o.total}" maxFractionDigits="0"/> ₫</b></span>
                                <span><fmt:message key="order.payment"/>&#32;<b><fmt:message key="order.method.${o.paymentMethod}"/></b></span>
                            </div>
                            <a class="u small" href="${ctx}/account/orders/view?id=${o.id}"><fmt:message key="account.orders.detail"/></a>
                        </article>
                    </c:forEach>
                </div>
                <c:if test="${result.totalPages > 1}">
                    <nav class="shop-pager" aria-label="<fmt:message key='account.orders.pages'/>" style="display:flex;gap:6px;margin-top:20px">
                        <c:forEach var="i" begin="1" end="${result.totalPages}">
                            <c:choose>
                                <c:when test="${i == result.page}"><span class="btn btn-ink" style="height:38px">${i}</span></c:when>
                                <c:otherwise><a class="btn btn-line" style="height:38px" href="${ctx}/account/orders?page=${i}">${i}</a></c:otherwise>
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
</body>
</html>
