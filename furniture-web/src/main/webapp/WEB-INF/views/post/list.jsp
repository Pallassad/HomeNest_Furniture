<%-- Danh sách bài viết cảm hứng đã đăng (F10). Không cần đăng nhập.
     Bài chưa có ảnh đại diện thì dùng khối màu + hình minh họa (màu xoay vòng). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <title><fmt:message key="posts.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/illustrations.jspf" %>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap post-page">
    <div class="acc-head">
        <h1><fmt:message key="common.inspiration"/></h1>
        <p class="grey"><fmt:message key="posts.lead"/></p>
    </div>

    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

    <c:choose>
        <c:when test="${empty result.items}">
            <div class="acc-empty">
                <b><fmt:message key="posts.empty"/></b>
                <p class="grey"><fmt:message key="posts.emptyHint"/></p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="three post-grid">
                <c:forEach var="p" items="${result.items}" varStatus="st">
                    <%@ include file="/WEB-INF/views/post/_card.jspf" %>
                </c:forEach>
            </div>

            <c:if test="${result.totalPages > 1}">
                <nav class="pub-pager" aria-label="<fmt:message key='users.pagination'/>">
                    <c:if test="${result.hasPrev}"><a class="u" href="${ctx}/posts?page=${result.page - 1}"><fmt:message key="posts.newer"/></a></c:if>
                    <span class="grey"><fmt:message key="posts.pageOf"><fmt:param value="${result.page}"/><fmt:param value="${result.totalPages}"/></fmt:message></span>
                    <c:if test="${result.hasNext}"><a class="u" href="${ctx}/posts?page=${result.page + 1}"><fmt:message key="posts.older"/></a></c:if>
                </nav>
            </c:if>
        </c:otherwise>
    </c:choose>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
