<%-- Thuê nội thất của tôi (Nguyễn Sĩ Minh Nhật, 08/12). Danh sách hợp đồng theo mã người dùng trong SESSION, mới nhất trước. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <title><fmt:message key="rental.mine.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap account">
    <%@ include file="/WEB-INF/views/account/_nav.jspf" %>

    <section class="acc-main">
        <div class="acc-head acc-head-row">
            <div>
                <h1><fmt:message key="rental.mine.nav"/></h1>
                <p class="grey"><fmt:message key="rental.mine.lead"/></p>
            </div>
            <a href="${ctx}/rentals" class="btn btn-line"><fmt:message key="rental.mine.browse"/></a>
        </div>

        <%@ include file="/WEB-INF/views/common/flash.jspf" %>

        <c:choose>
            <c:when test="${empty result.items}">
                <div class="acc-empty">
                    <b><fmt:message key="rental.mine.empty"/></b>
                    <p class="grey"><fmt:message key="rental.pd.lead"/></p>
                    <a href="${ctx}/rentals" class="btn btn-line"><fmt:message key="rental.mine.browse"/></a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="ord-list">
                    <c:forEach var="r" items="${result.items}">
                        <c:set var="st" value="${r.overdue ? 'OVERDUE' : r.status}"/>
                        <article class="ord-card ord-${st}">
                            <div class="ord-top">
                                <a class="mono u" href="${ctx}/account/rentals/view?id=${r.id}"><c:out value="${r.code}"/></a>
                                <span class="ord-st"><fmt:message key="rental.status.${st}"/></span>
                            </div>
                            <div class="ord-meta">
                                <span><c:forEach var="it" items="${r.items}" varStatus="s"><c:out value="${it.productName}"/> × ${it.qty}<c:if test="${not s.last}">, </c:if></c:forEach></span>
                            </div>
                            <div class="ord-meta">
                                <span><fmt:message key="rental.period"/>&#32;<b><c:out value="${r.startDateText}"/> – <c:out value="${r.endDateText}"/></b></span>
                                <span><fmt:message key="rental.payOnDelivery"/>&#32;<b><fmt:formatNumber value="${r.total}" maxFractionDigits="0"/> ₫</b></span>
                            </div>
                            <a class="u small" href="${ctx}/account/rentals/view?id=${r.id}"><fmt:message key="rental.mine.detail"/></a>
                        </article>
                    </c:forEach>
                </div>
                <c:if test="${result.totalPages > 1}">
                    <nav class="shop-pager" aria-label="<fmt:message key='rental.mine.pages'/>" style="display:flex;gap:6px;margin-top:20px">
                        <c:forEach var="i" begin="1" end="${result.totalPages}">
                            <c:choose>
                                <c:when test="${i == result.page}"><span class="btn btn-ink" style="height:38px">${i}</span></c:when>
                                <c:otherwise><a class="btn btn-line" style="height:38px" href="${ctx}/account/rentals?page=${i}">${i}</a></c:otherwise>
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
