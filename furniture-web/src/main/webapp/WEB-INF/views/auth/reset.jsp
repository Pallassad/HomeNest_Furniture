<%-- Đặt lại mật khẩu bằng link trong email. tokenValid = false: link sai, đã dùng hoặc hết hạn. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <meta name="referrer" content="no-referrer">
    <title><fmt:message key="reset.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/illustrations.jspf" %>
<div class="auth">
    <aside class="auth-art" style="background:var(--lilac)">
        <svg viewBox="0 0 720 900" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
            <rect width="720" height="900" fill="#dcd6ea"/><rect y="650" width="720" height="250" fill="#c9c1dc"/>
            <use href="#pendant" x="250" y="0" width="220" height="290" style="--c1:#2f5a4b;--c2:#264b3e"/>
            <use href="#chair" x="250" y="420" width="220" height="320" style="--c1:#d9573b;--c2:#efe9dc"/>
            <rect width="720" height="900" fill="url(#authFade4)"/>
            <defs><linearGradient id="authFade4" x1="0" y1="0" x2="0" y2="1"><stop offset=".6" stop-color="#000" stop-opacity="0"/><stop offset="1" stop-color="#000" stop-opacity=".35"/></linearGradient></defs>
        </svg>
        <a class="logo" href="${ctx}/">Homenest<span></span></a>
        <div class="caption">
            <b><fmt:message key="reset.artCaption"/></b>
        </div>
    </aside>

    <main class="auth-main">
        <div class="auth-top">
            <a href="${ctx}/" class="logo">Homenest<span></span></a>
            <a href="${ctx}/" class="u"><fmt:message key="common.backStore"/></a>
            <span class="grey"><a href="${ctx}/login" class="u" style="color:var(--ink)"><fmt:message key="common.signIn"/></a></span>
            <%@ include file="/WEB-INF/views/common/lang-switch.jspf" %>
        </div>

        <div class="auth-form">
            <c:choose>
                <c:when test="${not tokenValid}">
                    <h1><fmt:message key="reset.invalidHeading"/></h1>
                    <div class="alert alert-danger" role="alert"><span><fmt:message key="error.reset.invalid"/></span></div>
                    <a href="${ctx}/forgot-password" class="btn btn-ink btn-block" style="margin-top:8px"><fmt:message key="reset.requestAgain"/></a>
                </c:when>
                <c:otherwise>
                    <h1><fmt:message key="reset.heading"/></h1>
                    <p class="lead"><fmt:message key="reset.lead"/></p>

                    <%@ include file="/WEB-INF/views/common/flash.jspf" %>

                    <form action="${ctx}/reset-password" method="post" novalidate>
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                        <input type="hidden" name="token" value="<c:out value='${token}'/>">
                        <div class="fields">
                            <div class="field full">
                                <label for="password"><fmt:message key="account.password.new"/></label>
                                <div class="pw">
                                    <input type="password" id="password" name="password" maxlength="72" autocomplete="new-password" autofocus
                                           class="input ${not empty errors.password ? 'is-invalid' : ''}">
                                    <button type="button" data-toggle-password="password" aria-label="<fmt:message key='common.showPassword'/>"><fmt:message key="common.show"/></button>
                                </div>
                                <span class="invalid-feedback"><c:out value="${errors.password}"/></span>
                                <c:if test="${empty errors.password}"><span class="hint"><fmt:message key="common.passwordHint"/></span></c:if>
                            </div>
                            <div class="field full">
                                <label for="confirmPassword"><fmt:message key="account.password.confirm"/></label>
                                <input type="password" id="confirmPassword" name="confirmPassword" maxlength="72" autocomplete="new-password"
                                       class="input ${not empty errors.confirmPassword ? 'is-invalid' : ''}">
                                <span class="invalid-feedback"><c:out value="${errors.confirmPassword}"/></span>
                            </div>
                        </div>
                        <button type="submit" class="btn btn-ink btn-block" style="margin-top:24px"><fmt:message key="reset.submit"/></button>
                    </form>
                </c:otherwise>
            </c:choose>
        </div>
    </main>
</div>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
