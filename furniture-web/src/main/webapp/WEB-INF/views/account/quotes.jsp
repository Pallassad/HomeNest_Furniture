<%-- Báo giá của tôi (F9 – Nguyễn Ngọc Tường Vy). Danh sách lấy theo mã người dùng trong SESSION, mới nhất trước. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <link href="${ctx}/assets/css/quote.css" rel="stylesheet">
    <title><fmt:message key="quotes.mine.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap account">
    <%@ include file="/WEB-INF/views/account/_nav.jspf" %>

    <section class="acc-main">
        <div class="acc-head"><h1><fmt:message key="quotes.mine.nav"/></h1></div>

        <%@ include file="/WEB-INF/views/common/flash.jspf" %>

        <c:choose>
            <c:when test="${empty result.items}">
                <div class="acc-empty">
                    <b><fmt:message key="quotes.mine.empty"/></b>
                    <a href="${ctx}/quotes/new" class="btn btn-line"><fmt:message key="quotes.title"/></a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="ord-list">
                    <c:forEach var="q" items="${result.items}">
                        <article class="ord-card qt-${q.displayStatus}">
                            <div class="ord-top">
                                <a class="mono u" href="${ctx}/account/quotes/view?id=${q.id}"><c:out value="${q.code}"/></a>
                                <span class="ord-flags"><span class="ord-st"><fmt:message key="quotes.status.${q.displayStatus}"/></span></span>
                            </div>
                            <div class="ord-meta">
                                <span><b><c:out value="${q.companyName}"/></b></span>
                                <span><fmt:message key="quotes.col.created"/>&#32;<b><c:out value="${q.createdAtText}"/></b></span>
                                <c:if test="${not empty q.quotedTotal}"><span><fmt:message key="quotes.col.total"/>&#32;<b><fmt:formatNumber value="${q.quotedTotal}" maxFractionDigits="0"/> ₫</b></span></c:if>
                            </div>
                            <a class="u small" href="${ctx}/account/quotes/view?id=${q.id}"><fmt:message key="account.orders.detail"/></a>
                        </article>
                    </c:forEach>
                </div>
                <c:if test="${result.totalPages > 1}">
                    <nav class="shop-pager" aria-label="<fmt:message key='account.orders.pages'/>" style="display:flex;gap:6px;margin-top:20px">
                        <c:forEach var="i" begin="1" end="${result.totalPages}">
                            <c:choose>
                                <c:when test="${i == result.page}"><span class="btn btn-ink" style="height:38px">${i}</span></c:when>
                                <c:otherwise><a class="btn btn-line" style="height:38px" href="${ctx}/account/quotes?page=${i}">${i}</a></c:otherwise>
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
