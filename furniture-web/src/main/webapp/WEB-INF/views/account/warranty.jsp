<%-- Bảo hành của tôi (F12 – Nguyễn Ngọc Tường Vy). Danh sách lấy theo mã người dùng trong SESSION, mới nhất trước. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <link href="${ctx}/assets/css/warranty.css" rel="stylesheet">
    <title><fmt:message key="warranty.mine.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap account">
    <%@ include file="/WEB-INF/views/account/_nav.jspf" %>

    <section class="acc-main">
        <div class="acc-head">
            <h1><fmt:message key="warranty.mine.nav"/></h1>
        </div>

        <%@ include file="/WEB-INF/views/common/flash.jspf" %>

        <c:choose>
            <c:when test="${empty result.items}">
                <div class="acc-empty">
                    <b><fmt:message key="warranty.mine.empty"/></b>
                    <p class="grey"><fmt:message key="warranty.mine.howTo"/></p>
                    <a href="${ctx}/account/orders" class="btn btn-line"><fmt:message key="header.myOrders"/></a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="ord-list">
                    <c:forEach var="c" items="${result.items}">
                        <article class="ord-card wc-${c.status}">
                            <div class="ord-top">
                                <a class="mono u" href="${ctx}/account/warranty/view?id=${c.id}"><c:out value="${c.code}"/></a>
                                <span class="ord-flags"><span class="ord-st"><fmt:message key="warranty.status.${c.status}"/></span><c:if test="${c.paid}"><span class="wc-tag"><fmt:message key="warranty.paid"/></span></c:if></span>
                            </div>
                            <div class="ord-meta">
                                <span><b><c:out value="${c.orderItem.productName}"/></b></span>
                                <span><fmt:message key="warranty.type"/>&#32;<b><fmt:message key="warranty.type.${c.type}"/></b></span>
                                <span><fmt:message key="warranty.createdAt"/>&#32;<b><c:out value="${c.createdAtText}"/></b></span>
                            </div>
                            <a class="u small" href="${ctx}/account/warranty/view?id=${c.id}"><fmt:message key="account.orders.detail"/></a>
                        </article>
                    </c:forEach>
                </div>
                <c:if test="${result.totalPages > 1}">
                    <nav class="shop-pager" aria-label="<fmt:message key='account.orders.pages'/>" style="display:flex;gap:6px;margin-top:20px">
                        <c:forEach var="i" begin="1" end="${result.totalPages}">
                            <c:choose>
                                <c:when test="${i == result.page}"><span class="btn btn-ink" style="height:38px">${i}</span></c:when>
                                <c:otherwise><a class="btn btn-line" style="height:38px" href="${ctx}/account/warranty?page=${i}">${i}</a></c:otherwise>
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
