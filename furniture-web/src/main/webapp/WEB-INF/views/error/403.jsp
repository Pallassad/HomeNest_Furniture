<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <title><fmt:message key="error.403.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/illustrations.jspf" %>
<div class="error-page">
    <header class="header"><div class="wrap header-row"><span></span><a class="logo" href="${ctx}/">Homenest<span></span></a><span class="err-lang"><%@ include file="/WEB-INF/views/common/lang-switch.jspf" %></span></div></header>
    <div class="error-body">
        <main class="error-copy">
            <div class="error-code">403</div>
            <h1><fmt:message key="error.403.heading"/></h1>
            <p><c:choose><c:when test="${empty errorMessage}"><fmt:message key="error.403.default"/></c:when><c:otherwise><c:out value="${errorMessage}"/></c:otherwise></c:choose></p>
            <div style="display:flex;gap:10px;flex-wrap:wrap">
                <a href="${ctx}/" class="btn btn-ink"><fmt:message key="error.backHome"/></a>
                <c:if test="${empty sessionScope.currentUser}"><a href="${ctx}/login" class="btn btn-line"><fmt:message key="common.signIn"/></a></c:if>
            </div>
        </main>
        <div class="error-art" style="background:#d9573b" aria-hidden="true">
            <svg viewBox="0 0 600 600" preserveAspectRatio="xMidYMid slice">
                <rect width="600" height="600" fill="#d9573b"/><rect y="440" width="600" height="160" fill="#000" opacity=".08"/>
                <use href="#lounge" x="170" y="140" width="260" height="360" style="--c1:#efe9dc;--c2:#d9cfbe"/>
            </svg>
        </div>
    </div>
</div>
</body>
</html>
