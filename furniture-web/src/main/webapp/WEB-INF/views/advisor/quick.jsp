<%-- Trang gợi ý dự phòng theo bộ lọc, không gọi AI (F8 – Phạm Nhựt Gia Huy). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/shop.css" rel="stylesheet">
    <link href="${ctx}/assets/css/advisor.css?v=1" rel="stylesheet">
    <title><fmt:message key="ai.fallback.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap account">
    <%@ include file="/WEB-INF/views/account/_nav.jspf" %>

    <section class="acc-main">
        <div class="acc-head">
            <h1><fmt:message key="ai.fallback.title"/></h1>
        </div>
        <c:if test="${mock}"><div class="alert alert-info" role="status"><span><fmt:message key="ai.mockBanner"/></span></div></c:if>
        <%@ include file="/WEB-INF/views/common/flash.jspf" %>
        <div class="ai-fallback">
            <%@ include file="/WEB-INF/views/advisor/_fallback.jspf" %>
        </div>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
