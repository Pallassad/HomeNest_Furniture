<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <title><fmt:message key="login.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/illustrations.jspf" %>
<div class="auth">
    <%@ include file="/WEB-INF/views/auth/_art.jspf" %>

    <c:url var="registerUrl" value="/register"><c:if test="${not empty next}"><c:param name="next" value="${next}"/></c:if></c:url>
    <main class="auth-main">
        <div class="auth-top">
            <a href="${ctx}/" class="logo">Homenest<span></span></a>
            <a href="${ctx}/" class="u"><fmt:message key="common.backStore"/></a>
            <span class="grey"><fmt:message key="login.noAccountYet"/>&#32;<a href="${registerUrl}" class="u" style="color:var(--ink)"><fmt:message key="common.signUp"/></a></span>
            <%@ include file="/WEB-INF/views/common/lang-switch.jspf" %>
        </div>

        <div class="auth-form">
            <div class="auth-tabs"><a href="${ctx}/login" class="on"><fmt:message key="common.signIn"/></a><a href="${registerUrl}" class=""><fmt:message key="common.signUp"/></a></div>
            <h1><fmt:message key="common.signIn"/></h1>
            <p class="lead"><fmt:message key="login.bothCustomersStoreStaff"/></p>

            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <form action="${ctx}/login" method="post" novalidate>
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <input type="hidden" name="next" value="<c:out value='${next}'/>">

                <div class="fields">
                    <div class="field full">
                        <label for="login"><fmt:message key="login.usernameEmail"/></label>
                        <input class="input" type="text" id="login" name="login" required autofocus
                               autocomplete="username" maxlength="255" value="<c:out value='${login}'/>">
                    </div>
                    <div class="field full">
                        <div style="display:flex;justify-content:space-between;align-items:baseline">
                            <label for="password"><fmt:message key="common.password"/></label>
                            <a href="${ctx}/forgot-password" class="small u"><fmt:message key="login.forgotPassword"/></a>
                        </div>
                        <div class="pw">
                            <input class="input" type="password" id="password" name="password" required autocomplete="current-password" maxlength="72">
                            <button type="button" data-toggle-password="password" aria-label="<fmt:message key='common.showPassword'/>"><fmt:message key="common.show"/></button>
                        </div>
                    </div>
                </div>
                <button type="submit" class="btn btn-ink btn-block" style="margin-top:24px"><fmt:message key="common.signIn"/></button>
            </form>

            <p class="auth-foot"><fmt:message key="login.footNote"/></p>
        </div>
    </main>
</div>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
