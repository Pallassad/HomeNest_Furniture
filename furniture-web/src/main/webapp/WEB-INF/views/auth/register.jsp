<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <title><fmt:message key="register.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/illustrations.jspf" %>
<div class="auth">
    <aside class="auth-art" style="background:var(--sky)">
        <svg viewBox="0 0 720 900" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
            <rect width="720" height="900" fill="#a9c8e3"/><rect y="650" width="720" height="250" fill="#8fb3d4"/>
            <use href="#pendant" x="250" y="0" width="220" height="290" style="--c1:#d9573b;--c2:#bf4a30"/>
            <use href="#table" x="170" y="470" width="380" height="300" style="--c1:#efe9dc;--c2:#d9cfbe"/>
            <use href="#chair" x="40" y="430" width="200" height="300" style="--c1:#5b3a4a;--c2:#efe9dc"/>
            <use href="#chair" x="480" y="430" width="200" height="300" style="--c1:#5b3a4a;--c2:#efe9dc"/>
            <use href="#vase" x="330" y="380" width="70" height="120" style="--c1:#e9b949"/>
            <rect width="720" height="900" fill="url(#authFade2)"/>
            <defs><linearGradient id="authFade2" x1="0" y1="0" x2="0" y2="1"><stop offset=".6" stop-color="#000" stop-opacity="0"/><stop offset="1" stop-color="#000" stop-opacity=".35"/></linearGradient></defs>
        </svg>
        <a class="logo" href="${ctx}/">Homenest<span></span></a>
        <div class="caption">
            <b><fmt:message key="register.artCaption"/></b>
            <span><fmt:message key="register.artProducts"/></span>
        </div>
    </aside>

    <main class="auth-main">
        <div class="auth-top">
            <a href="${ctx}/" class="logo">Homenest<span></span></a>
            <a href="${ctx}/" class="u"><fmt:message key="common.backStore"/></a>
            <span class="grey"><fmt:message key="register.alreadyHaveAccount"/>&#32;<a href="${ctx}/login" class="u" style="color:var(--ink)"><fmt:message key="common.signIn"/></a></span>
            <%@ include file="/WEB-INF/views/common/lang-switch.jspf" %>
        </div>

        <div class="auth-form wide">
            <h1><fmt:message key="common.createAccount"/></h1>
            <p class="lead"><fmt:message key="register.takesAboutMinuteFields"/></p>

            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <form action="${ctx}/register" method="post" novalidate>
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

                <div class="fields">
                    <div class="field">
                        <label for="fullName"><fmt:message key="common.fullNameRequired"/></label>
                        <input type="text" id="fullName" name="fullName" maxlength="100" autocomplete="name"
                               class="input ${not empty errors.fullName ? 'is-invalid' : ''}" value="<c:out value='${form.fullName}'/>">
                        <span class="invalid-feedback"><c:out value="${errors.fullName}"/></span>
                    </div>
                    <div class="field">
                        <label for="phone"><fmt:message key="common.phoneNumber"/></label>
                        <input type="tel" id="phone" name="phone" maxlength="10" autocomplete="tel" inputmode="numeric" placeholder="0912345678"
                               class="input ${not empty errors.phone ? 'is-invalid' : ''}" value="<c:out value='${form.phone}'/>">
                        <span class="invalid-feedback"><c:out value="${errors.phone}"/></span>
                    </div>
                    <div class="field">
                        <label for="username"><fmt:message key="common.usernameRequired"/></label>
                        <input type="text" id="username" name="username" maxlength="50" autocomplete="username"
                               pattern="[A-Za-z0-9_.]{3,50}" title="<fmt:message key='error.username.format'/>" data-live-check
                               class="input ${not empty errors.username ? 'is-invalid' : ''}" value="<c:out value='${form.username}'/>">
                        <span class="invalid-feedback"><c:out value="${errors.username}"/></span>
                        <span class="hint"><fmt:message key="common.usernameHint"/></span>
                    </div>
                    <div class="field">
                        <label for="email"><fmt:message key="common.emailRequired"/></label>
                        <input type="email" id="email" name="email" maxlength="255" autocomplete="email"
                               class="input ${not empty errors.email ? 'is-invalid' : ''}" value="<c:out value='${form.email}'/>">
                        <span class="invalid-feedback"><c:out value="${errors.email}"/></span>
                    </div>
                    <div class="field">
                        <label for="password"><fmt:message key="common.passwordRequired"/></label>
                        <div class="pw">
                            <input type="password" id="password" name="password" maxlength="72" autocomplete="new-password"
                                   class="input ${not empty errors.password ? 'is-invalid' : ''}">
                            <button type="button" data-toggle-password="password" aria-label="<fmt:message key='common.showPassword'/>"><fmt:message key="common.show"/></button>
                        </div>
                        <span class="invalid-feedback"><c:out value="${errors.password}"/></span>
                        <c:if test="${empty errors.password}"><span class="hint"><fmt:message key="common.passwordHint"/></span></c:if>
                    </div>
                    <div class="field">
                        <label for="confirmPassword"><fmt:message key="common.confirmPasswordRequired"/></label>
                        <input type="password" id="confirmPassword" name="confirmPassword" maxlength="72" autocomplete="new-password"
                               class="input ${not empty errors.confirmPassword ? 'is-invalid' : ''}">
                        <span class="invalid-feedback"><c:out value="${errors.confirmPassword}"/></span>
                    </div>
                    <label class="check field full" for="agree">
                        <input type="checkbox" id="agree" name="agree" value="1">
                        <span><fmt:message key="register.iAgree"/>&#32;<button type="button" class="u js-coming-soon" data-feature="<fmt:message key='register.termsUse2'/>"><fmt:message key="register.termsUse"/></button> <fmt:message key="register.thisStore"/></span>
                    </label>
                </div>

                <button type="submit" class="btn btn-ink btn-block" style="margin-top:24px"><fmt:message key="common.createAccount"/></button>
            </form>
        </div>
    </main>
</div>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
