<%-- Đổi mật khẩu: bắt buộc đúng mật khẩu hiện tại, mật khẩu mới khác mật khẩu cũ. Form không giữ lại mật khẩu khi có lỗi. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <title><fmt:message key="account.password.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap account">
    <%@ include file="/WEB-INF/views/account/_nav.jspf" %>

    <section class="acc-main">
        <div class="acc-head">
            <h1><fmt:message key="account.password.heading"/></h1>
            <p class="grey"><fmt:message key="account.password.lead"/></p>
        </div>

        <%@ include file="/WEB-INF/views/common/flash.jspf" %>

        <form class="acc-card acc-narrow" action="${ctx}/account/password" method="post" novalidate>
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <%-- Ô ẩn giúp trình quản lý mật khẩu biết đang đổi mật khẩu cho tài khoản nào --%>
            <input type="text" name="username" value="<c:out value='${sessionScope.currentUser.username}'/>" autocomplete="username" hidden>
            <div class="fields">
                <div class="field full">
                    <label for="currentPassword"><fmt:message key="account.password.current"/></label>
                    <div class="pw">
                        <input type="password" id="currentPassword" name="currentPassword" maxlength="72" autocomplete="current-password"
                               class="input ${not empty errors.currentPassword ? 'is-invalid' : ''}">
                        <button type="button" data-toggle-password="currentPassword" aria-label="<fmt:message key='common.showPassword'/>"><fmt:message key="common.show"/></button>
                    </div>
                    <span class="invalid-feedback"><c:out value="${errors.currentPassword}"/></span>
                </div>
                <div class="field full">
                    <label for="password"><fmt:message key="account.password.new"/></label>
                    <div class="pw">
                        <input type="password" id="password" name="password" maxlength="72" autocomplete="new-password"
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
            <div class="acc-actions">
                <button type="submit" class="btn btn-ink"><fmt:message key="account.password.save"/></button>
                <a href="${ctx}/forgot-password" class="u small"><fmt:message key="login.forgotPassword"/></a>
            </div>
        </form>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
