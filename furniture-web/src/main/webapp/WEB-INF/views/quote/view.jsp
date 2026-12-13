<%-- Xem báo giá bằng link có token (F9 – Nguyễn Ngọc Tường Vy). Link sai / hết hiệu lực hiện cùng 1 câu. no-referrer để token không lọt sang trang khác qua header Referer. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <meta name="referrer" content="no-referrer">
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <link href="${ctx}/assets/css/quote.css" rel="stylesheet">
    <title><fmt:message key="quotes.view.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap sr-page">
    <div class="acc-head"><h1><fmt:message key="quotes.view.title"/></h1></div>
    <%@ include file="/WEB-INF/views/common/flash.jspf" %>
    <c:choose>
        <c:when test="${empty q}">
            <div class="acc-empty"><b><fmt:message key="quotes.notFound"/></b>
                <a href="${ctx}/quotes/new" class="btn btn-line"><fmt:message key="quotes.title"/></a></div>
        </c:when>
        <c:otherwise>
            <c:set var="tokenMode" value="${true}"/>
            <%@ include file="/WEB-INF/views/quote/_detail.jspf" %>
        </c:otherwise>
    </c:choose>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
