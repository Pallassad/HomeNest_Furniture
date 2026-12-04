<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <title><fmt:message key="login.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/illustrations.jspf" %>
<div class="auth">
    <aside class="auth-art" style="background:var(--mustard)">
        <svg viewBox="0 0 720 900" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
            <rect width="720" height="900" fill="#e9b949"/><rect y="640" width="720" height="260" fill="#d9a63a"/>
            <rect x="110" y="150" width="220" height="280" fill="#f3e3b5"/><rect x="126" y="166" width="188" height="248" fill="#d9573b"/>
            <use href="#lounge" x="160" y="400" width="340" height="360" style="--c1:#2f5a4b;--c2:#264b3e"/>
            <use href="#floorlamp" x="480" y="260" width="170" height="400" style="--c1:#f1cfc4"/>
            <rect width="720" height="900" fill="url(#authFade)"/>
            <defs><linearGradient id="authFade" x1="0" y1="0" x2="0" y2="1"><stop offset=".6" stop-color="#000" stop-opacity="0"/><stop offset="1" stop-color="#000" stop-opacity=".35"/></linearGradient></defs>
        </svg>
        <a class="logo" href="${ctx}/">Homenest<span></span></a>
        <div class="caption">
            <b><fmt:message key="login.artCaption"/></b>
            <span><fmt:message key="login.artProducts"/></span>
        </div>
    </aside>

    <main class="auth-main">
        <div class="auth-top">
            <a href="${ctx}/" class="logo">Homenest<span></span></a>
            <a href="${ctx}/" class="u"><fmt:message key="common.backStore"/></a>
            <span class="grey"><fmt:message key="login.noAccountYet"/>&#32;<a href="${ctx}/register" class="u" style="color:var(--ink)"><fmt:message key="common.signUp"/></a></span>
            <%@ include file="/WEB-INF/views/common/lang-switch.jspf" %>
        </div>

        <div class="auth-form">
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
