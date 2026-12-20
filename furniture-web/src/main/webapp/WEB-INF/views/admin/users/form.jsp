<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <c:set var="isEdit" value="${not empty editing}"/>
    <title><fmt:message key="${isEdit ? 'userForm.title.edit' : 'userForm.title.add'}"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<c:set var="isSelf" value="${isEdit and editing.id == sessionScope.currentUser.id}"/>
<fmt:message key="common.users" var="crumb"/>
<c:set var="crumbHref" value="/admin/users"/>
<fmt:message key="${isEdit ? 'userForm.crumb.edit' : 'userForm.crumb.add'}" var="crumbSub"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <div class="ph">
                <div>
                    <h1>
                        <c:choose>
                            <c:when test="${isEdit}"><c:out value="${editing.fullName}"/></c:when>
                            <c:otherwise><fmt:message key="common.addUser"/></c:otherwise>
                        </c:choose>
                    </h1>
                    <c:choose>
                        <c:when test="${isEdit}">
                            <div class="meta">
                                <span><fmt:message key="common.username"/>&#32;<b class="mono">@<c:out value="${editing.username}"/></b></span>
                                <span><fmt:message key="userForm.created"/>&#32;<b><c:out value="${editing.createdAtText}"/></b></span>
                                <span><fmt:message key="common.lastSignIn"/>&#32;<b><c:choose><c:when test="${empty editing.lastLoginAt}"><fmt:message key="user.neverSignedIn"/></c:when><c:otherwise><c:out value="${editing.lastLoginAtText}"/></c:otherwise></c:choose></b></span>
                            </div>
                        </c:when>
                        <c:otherwise><p><fmt:message key="userForm.intro"/></p></c:otherwise>
                    </c:choose>
                </div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/admin/users"><svg class="ic"><use href="#i-arrow-left"/></svg><fmt:message key="userForm.backToList"/></a>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <form action="${ctx}/admin/users/${isEdit ? 'update' : 'create'}" method="post" novalidate class="card form-card">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <c:if test="${isEdit}"><input type="hidden" name="id" value="${editing.id}"></c:if>

                <section class="set">
                    <div><h3><fmt:message key="userForm.details"/></h3><p><fmt:message key="userForm.detailsNote"/></p></div>
                    <div class="form">
                        <div class="fld">
                            <label for="username"><fmt:message key="common.usernameRequired"/></label>
                            <c:choose>
                                <c:when test="${isEdit}">
                                    <input class="inp" type="text" id="username" value="<c:out value='${editing.username}'/>" disabled>
                                    <span class="hint"><fmt:message key="userForm.cannotChangedAfterCreation"/></span>
                                </c:when>
                                <c:otherwise>
                                    <input type="text" id="username" name="username" maxlength="50" autocomplete="off"
                                           pattern="[A-Za-z0-9_.]{3,50}" title="<fmt:message key='error.username.format'/>" data-live-check
                                           class="inp ${not empty errors.username ? 'is-invalid' : ''}" value="<c:out value='${form.username}'/>">
                                    <span class="invalid-feedback"><c:out value="${errors.username}"/></span>
                                    <span class="hint"><fmt:message key="common.usernameHint"/></span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                        <div class="fld">
                            <label for="email"><fmt:message key="common.emailRequired"/></label>
                            <input type="email" id="email" name="email" maxlength="255" autocomplete="off"
                                   class="inp ${not empty errors.email ? 'is-invalid' : ''}" value="<c:out value='${form.email}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.email}"/></span>
                        </div>
                        <div class="fld">
                            <label for="fullName"><fmt:message key="common.fullNameRequired"/></label>
                            <input type="text" id="fullName" name="fullName" maxlength="100"
                                   class="inp ${not empty errors.fullName ? 'is-invalid' : ''}" value="<c:out value='${form.fullName}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.fullName}"/></span>
                        </div>
                        <div class="fld">
                            <label for="phone"><fmt:message key="common.phoneNumber"/></label>
                            <input type="tel" id="phone" name="phone" maxlength="10" inputmode="numeric"
                                   class="inp ${not empty errors.phone ? 'is-invalid' : ''}" value="<c:out value='${form.phone}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.phone}"/></span>
                        </div>
                    </div>
                </section>

                <section class="set">
                    <div><h3><fmt:message key="userForm.permissions"/></h3><p><fmt:message key="userForm.permissionsNote"/></p></div>
                    <div class="form">
                        <div class="fld">
                            <label for="role"><fmt:message key="userForm.role"/></label>
                            <%-- Không tự đổi vai trò của mình: disabled + gửi giá trị cũ qua input ẩn --%>
                            <select id="role" ${isSelf ? 'disabled' : 'name="role"'} class="inp ${not empty errors.role ? 'is-invalid' : ''}">
                                <c:forEach var="r" items="${roles}"><option value="${r}" ${form.role == r ? 'selected' : ''}><fmt:message key="role.${r}"/></option></c:forEach>
                            </select>
                            <c:if test="${isSelf}">
                                <input type="hidden" name="role" value="${form.role}">
                                <span class="hint"><fmt:message key="userForm.youCannotChangeOwn"/></span>
                            </c:if>
                            <c:if test="${not isSelf}"><span class="hint"><fmt:message key="userForm.perm.roleHint"/></span></c:if>
                            <span class="invalid-feedback"><c:out value="${errors.role}"/></span>
                        </div>
                        <div class="fld">
                            <label for="status"><fmt:message key="userForm.status"/></label>
                            <select id="status" ${isSelf ? 'disabled' : 'name="status"'} class="inp ${not empty errors.status ? 'is-invalid' : ''}">
                                <c:forEach var="s" items="${statuses}"><option value="${s}" ${form.status == s ? 'selected' : ''}><fmt:message key="status.${s}"/></option></c:forEach>
                            </select>
                            <c:if test="${isSelf}"><input type="hidden" name="status" value="${form.status}"></c:if>
                            <span class="invalid-feedback"><c:out value="${errors.status}"/></span>
                        </div>
                    </div>
                </section>

                <%-- Chức năng được phép dùng: chỉ cho vai trò Nhân viên. admin.js ẩn/hiện khối này khi đổi #role.
                     ADMIN luôn toàn quyền, CUSTOMER không vào khu quản trị: server bỏ qua các ô tick của 2 vai trò này. --%>
                <section class="set perm-set" id="permSet" data-perm-role="STAFF" ${form.role == 'STAFF' ? '' : 'hidden'}>
                    <div>
                        <h3><fmt:message key="userForm.perm.title"/></h3>
                        <p><fmt:message key="userForm.perm.note"/></p>
                        <div class="perm-tools">
                            <button type="button" class="btn sm" data-perm-all><fmt:message key="userForm.perm.selectAll"/></button>
                            <button type="button" class="btn sm ghost" data-perm-none><fmt:message key="userForm.perm.clearAll"/></button>
                        </div>
                    </div>
                    <div>
                        <div class="perm-grid ${not empty errors.permissions ? 'is-invalid' : ''}" role="group" aria-label="<fmt:message key='userForm.perm.title'/>">
                            <c:forEach var="g" items="${permGroups}">
                                <fieldset class="perm-grp">
                                    <legend><fmt:message key="${g.labelKey}"/></legend>
                                    <c:forEach var="p" items="${g.permissions}">
                                        <label class="perm-ck">
                                            <input type="checkbox" name="perm" value="${p.code}" ${form.permissionCodes[p.code] ? 'checked' : ''}>
                                            <span><fmt:message key="${p.labelKey}"/></span>
                                        </label>
                                    </c:forEach>
                                </fieldset>
                            </c:forEach>
                        </div>
                        <span class="invalid-feedback"><c:out value="${errors.permissions}"/></span>
                        <span class="hint"><span data-perm-count>${fn:length(form.permissions)}</span>/<c:out value="${permTotal}"/>&#32;<fmt:message key="userForm.perm.selected"/> · <fmt:message key="userForm.perm.adminOnlyHint"/></span>
                    </div>
                </section>

                <section class="set">
                    <div><h3><fmt:message key="${isEdit ? 'userForm.pw.title.edit' : 'userForm.pw.title.add'}"/></h3>
                        <p><fmt:message key="${isEdit ? 'userForm.pw.note.edit' : 'userForm.pw.note.add'}"/></p></div>
                    <div class="form">
                        <div class="fld">
                            <label for="password"><fmt:message key="${isEdit ? 'userForm.pw.label.edit' : 'userForm.pw.label.add'}"/></label>
                            <div class="pw">
                                <input type="password" id="password" name="password" maxlength="72" autocomplete="new-password"
                                       class="inp ${not empty errors.password ? 'is-invalid' : ''}">
                                <button type="button" data-toggle-password="password" aria-label="<fmt:message key='common.showPassword'/>"><fmt:message key="common.show"/></button>
                            </div>
                            <span class="invalid-feedback"><c:out value="${errors.password}"/></span>
                            <c:if test="${empty errors.password}"><span class="hint"><fmt:message key="common.passwordHint"/></span></c:if>
                        </div>
                        <div class="fld">
                            <label for="confirmPassword"><fmt:message key="common.confirmPassword"/></label>
                            <input type="password" id="confirmPassword" name="confirmPassword" maxlength="72" autocomplete="new-password"
                                   class="inp ${not empty errors.confirmPassword ? 'is-invalid' : ''}">
                            <span class="invalid-feedback"><c:out value="${errors.confirmPassword}"/></span>
                        </div>
                    </div>
                </section>

                <div class="form-actions">
                    <a class="btn ghost" href="${ctx}/admin/users"><fmt:message key="common.cancel"/></a>
                    <button type="submit" class="btn pri"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="${isEdit ? 'userForm.saveChanges' : 'common.createAccount'}"/></button>
                </div>
            </form>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
