<%-- Trang cá nhân: xem / sửa họ tên, email, số điện thoại. Tên đăng nhập và vai trò chỉ xem. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <title><fmt:message key="account.profile.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap account">
    <%@ include file="/WEB-INF/views/account/_nav.jspf" %>

    <section class="acc-main">
        <div class="acc-head">
            <h1><fmt:message key="account.profile.heading"/></h1>
            <p class="grey"><fmt:message key="account.profile.lead"/></p>
        </div>

        <%@ include file="/WEB-INF/views/common/flash.jspf" %>

        <dl class="acc-facts">
            <div><dt><fmt:message key="common.username"/></dt><dd>@<c:out value="${user.username}"/></dd></div>
            <div><dt><fmt:message key="common.role"/></dt><dd><fmt:message key="role.${user.role}"/></dd></div>
            <div><dt><fmt:message key="account.profile.memberSince"/></dt><dd><c:out value="${fn:substring(user.createdAtText, 0, 10)}"/></dd></div>
        </dl>

        <form class="acc-card" action="${ctx}/account/profile" method="post" novalidate>
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <div class="fields">
                <div class="field full">
                    <label for="fullName"><fmt:message key="common.fullNameRequired"/></label>
                    <input type="text" id="fullName" name="fullName" maxlength="100" autocomplete="name"
                           class="input ${not empty errors.fullName ? 'is-invalid' : ''}" value="<c:out value='${form.fullName}'/>">
                    <span class="invalid-feedback"><c:out value="${errors.fullName}"/></span>
                </div>
                <div class="field">
                    <label for="email"><fmt:message key="common.emailRequired"/></label>
                    <input type="email" id="email" name="email" maxlength="255" autocomplete="email"
                           class="input ${not empty errors.email ? 'is-invalid' : ''}" value="<c:out value='${form.email}'/>">
                    <span class="invalid-feedback"><c:out value="${errors.email}"/></span>
                </div>
                <div class="field">
                    <label for="phone"><fmt:message key="common.phoneNumber"/></label>
                    <input type="tel" id="phone" name="phone" maxlength="20" autocomplete="tel" inputmode="tel" placeholder="0912 345 678"
                           class="input ${not empty errors.phone ? 'is-invalid' : ''}" value="<c:out value='${form.phone}'/>">
                    <span class="invalid-feedback"><c:out value="${errors.phone}"/></span>
                    <span class="hint"><fmt:message key="account.phoneHint"/></span>
                </div>
            </div>
            <div class="acc-actions">
                <button type="submit" class="btn btn-ink"><fmt:message key="account.profile.save"/></button>
                <a href="${ctx}/account/password" class="u small"><fmt:message key="account.nav.password"/></a>
            </div>
        </form>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
