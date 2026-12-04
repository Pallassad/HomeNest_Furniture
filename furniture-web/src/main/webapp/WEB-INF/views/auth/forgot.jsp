<%-- Quên mật khẩu: nhập email, server gửi link đặt lại (hết hạn sau 30 phút).
     Luôn hiện cùng 1 thông báo dù email có tài khoản hay không. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <title><fmt:message key="forgot.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/illustrations.jspf" %>
<div class="auth">
    <aside class="auth-art" style="background:var(--pine)">
        <svg viewBox="0 0 720 900" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
            <rect width="720" height="900" fill="#2f5a4b"/><rect y="640" width="720" height="260" fill="#264b3e"/>
            <use href="#floorlamp" x="90" y="250" width="170" height="400" style="--c1:#e9b949"/>
            <use href="#lounge" x="230" y="400" width="340" height="360" style="--c1:#f1cfc4;--c2:#e2b9ac"/>
            <rect width="720" height="900" fill="url(#authFade3)"/>
            <defs><linearGradient id="authFade3" x1="0" y1="0" x2="0" y2="1"><stop offset=".6" stop-color="#000" stop-opacity="0"/><stop offset="1" stop-color="#000" stop-opacity=".35"/></linearGradient></defs>
        </svg>
        <a class="logo" href="${ctx}/">Homenest<span></span></a>
        <div class="caption">
            <b><fmt:message key="forgot.artCaption"/></b>
        </div>
    </aside>

    <main class="auth-main">
        <div class="auth-top">
            <a href="${ctx}/" class="logo">Homenest<span></span></a>
            <a href="${ctx}/" class="u"><fmt:message key="common.backStore"/></a>
            <span class="grey"><fmt:message key="forgot.remembered"/>&#32;<a href="${ctx}/login" class="u" style="color:var(--ink)"><fmt:message key="common.signIn"/></a></span>
            <%@ include file="/WEB-INF/views/common/lang-switch.jspf" %>
        </div>

        <div class="auth-form">
            <h1><fmt:message key="forgot.heading"/></h1>
            <p class="lead"><fmt:message key="forgot.lead"/></p>

            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <form action="${ctx}/forgot-password" method="post" novalidate>
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <div class="fields">
                    <div class="field full">
                        <label for="email"><fmt:message key="common.emailRequired"/></label>
                        <input type="email" id="email" name="email" maxlength="255" autocomplete="email" autofocus
                               class="input ${not empty errors.email ? 'is-invalid' : ''}" value="<c:out value='${email}'/>">
                        <span class="invalid-feedback"><c:out value="${errors.email}"/></span>
                    </div>
                </div>
                <button type="submit" class="btn btn-ink btn-block" style="margin-top:24px"><fmt:message key="forgot.submit"/></button>
            </form>

            <p class="auth-foot"><fmt:message key="forgot.footNote"/></p>
        </div>
    </main>
</div>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
