<%-- Lịch sử tư vấn AI của tôi (F8 – Phạm Nhựt Gia Huy). Chỉ phiên của khách đang đăng nhập; khách không xóa phiên. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <link href="${ctx}/assets/css/advisor.css?v=1" rel="stylesheet">
    <title><fmt:message key="ai.mine.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap account">
    <%@ include file="/WEB-INF/views/account/_nav.jspf" %>

    <section class="acc-main">
        <div class="acc-head acc-head-row">
            <div><h1><fmt:message key="ai.mine.title"/></h1></div>
            <a href="${ctx}/account/advisor/new" class="btn btn-ink"><fmt:message key="ai.newSession"/></a>
        </div>
        <%@ include file="/WEB-INF/views/common/flash.jspf" %>

        <c:choose>
            <c:when test="${empty result.items}">
                <div class="acc-empty">
                    <b><fmt:message key="ai.mine.empty"/></b>
                    <p><a href="${ctx}/account/advisor/new" class="btn btn-line"><fmt:message key="ai.newSession"/></a></p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="ord-list">
                    <c:forEach var="x" items="${result.items}">
                        <article class="ord-card">
                            <div class="ord-top">
                                <a class="u" href="${ctx}/account/advisor/view?id=${x.id}"><b><c:out value="${x.title}"/></b></a>
                                <span class="ord-st"><fmt:message key="catalog.group.${x.spaceGroup}"/></span>
                            </div>
                            <div class="ord-meta">
                                <span><fmt:message key="ai.col.messages"/>&#32;<b>${x.messageCount}</b></span>
                                <span><fmt:message key="ai.col.updated"/>&#32;<b><c:out value="${x.updatedAtText}"/></b></span>
                            </div>
                        </article>
                    </c:forEach>
                </div>
                <c:if test="${result.totalPages > 1}">
                    <nav class="shop-pager" aria-label="<fmt:message key='account.orders.pages'/>" style="display:flex;gap:6px;margin-top:20px">
                        <c:forEach var="i" begin="1" end="${result.totalPages}">
                            <c:choose>
                                <c:when test="${i == result.page}"><span class="btn btn-ink" style="height:38px">${i}</span></c:when>
                                <c:otherwise><a class="btn btn-line" style="height:38px" href="${ctx}/account/advisor?page=${i}">${i}</a></c:otherwise>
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
