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
    <%@ include file="/WEB-INF/views/auth/_art.jspf" %>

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
