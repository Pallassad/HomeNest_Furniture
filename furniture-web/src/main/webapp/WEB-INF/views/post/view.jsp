<%-- Trang đọc 1 bài viết (F10). Nội dung bài in thẳng HTML (không c:out) vì
     PostService đã lọc bằng HtmlUtil.clean trước khi lưu; mọi chỗ khác vẫn dùng c:out. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <title><c:out value="${post.title}"/> · Homenest</title>
    <link href="${ctx}/assets/css/catalog.css" rel="stylesheet">
    <c:if test="${not empty post.summary}"><meta name="description" content="<c:out value='${post.summary}'/>"></c:if>
</head>
<body>
<%@ include file="/WEB-INF/views/common/illustrations.jspf" %>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap post-page">
    <article class="article">
        <a class="u grey small" href="${ctx}/posts">← <fmt:message key="common.inspiration"/></a>
        <h1><c:out value="${post.title}"/></h1>
        <p class="article-meta grey">
            <fmt:message key="posts.metaFull">
                <fmt:param value="${post.publishedAtText}"/>
                <fmt:param value="${post.readMinutes}"/>
                <fmt:param value="${post.viewCount}"/>
            </fmt:message>
        </p>
        <c:if test="${not empty post.space}">
            <p><a class="post-space" href="${ctx}/posts?spaceId=${post.space.id}"><c:out value="${post.space.name}"/></a></p>
        </c:if>
        <c:if test="${not empty post.summary}"><p class="article-lead"><c:out value="${post.summary}"/></p></c:if>
        <c:if test="${not empty post.thumbnail}">
            <img class="article-cover" src="${fn:startsWith(post.thumbnail, '/') ? ctx : ''}<c:out value='${post.thumbnail}'/>" alt="">
        </c:if>
        <div class="article-body">${body}</div>
    </article>

    <c:if test="${not empty products}">
        <section class="sec">
            <div class="sec-head">
                <h2><fmt:message key="posts.products"/></h2>
                <c:if test="${not empty post.space}">
                    <a href="${ctx}/products?spaceId=${post.space.id}" class="u"><fmt:message key="posts.spaceShop"><fmt:param><c:out value="${post.space.name}"/></fmt:param></fmt:message></a>
                </c:if>
            </div>
            <div class="products">
                <c:forEach var="p" items="${products}"><%@ include file="/WEB-INF/views/product/_card.jspf" %></c:forEach>
            </div>
        </section>
    </c:if>

    <c:if test="${not empty related}">
        <section class="sec">
            <div class="sec-head"><h2><fmt:message key="posts.more"/></h2><a href="${ctx}/posts" class="u"><fmt:message key="home.allArticles"/></a></div>
            <div class="three">
                <c:forEach var="p" items="${related}" varStatus="st">
                    <%@ include file="/WEB-INF/views/post/_card.jspf" %>
                </c:forEach>
            </div>
        </section>
    </c:if>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
