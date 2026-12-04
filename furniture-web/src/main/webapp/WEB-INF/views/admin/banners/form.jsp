<%-- Form thêm / sửa banner (F10, chỉ ADMIN). Form gửi multipart nên token CSRF gửi
     kèm trên URL (lý do xem admin/posts/form.jsp). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <c:set var="isEdit" value="${not empty editing}"/>
    <title><fmt:message key="${isEdit ? 'banners.form.editTitle' : 'banners.form.addTitle'}"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="nav.homeBanners" var="crumb"/>
<c:set var="crumbHref" value="/admin/banners"/>
<fmt:message key="${isEdit ? 'banners.form.crumbEdit' : 'banners.form.crumbAdd'}" var="crumbSub"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <div class="ph">
                <div>
                    <h1>
                        <c:choose>
                            <c:when test="${isEdit}"><c:out value="${editing.title}"/></c:when>
                            <c:otherwise><fmt:message key="banners.admin.add"/></c:otherwise>
                        </c:choose>
                    </h1>
                    <p><fmt:message key="banners.form.intro"/></p>
                </div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/admin/banners"><svg class="ic"><use href="#i-arrow-left"/></svg><fmt:message key="banners.form.back"/></a>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <form action="${ctx}/admin/banners/${isEdit ? 'update' : 'create'}?_csrf=${sessionScope.csrfToken}" method="post"
                  enctype="multipart/form-data" novalidate class="card form-card">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <c:if test="${isEdit}"><input type="hidden" name="id" value="${editing.id}"></c:if>

                <section class="set">
                    <div><h3><fmt:message key="banners.form.content"/></h3><p><fmt:message key="banners.form.contentNote"/></p></div>
                    <div class="form">
                        <div class="fld full">
                            <label for="title"><fmt:message key="banners.form.titleLabel"/></label>
                            <input type="text" id="title" name="title" maxlength="200"
                                   class="inp ${not empty errors.title ? 'is-invalid' : ''}" value="<c:out value='${form.title}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.title}"/></span>
                            <span class="hint"><fmt:message key="banners.form.titleHint"/></span>
                        </div>
                        <div class="fld full">
                            <label for="linkUrl"><fmt:message key="banners.form.link"/></label>
                            <input type="text" id="linkUrl" name="linkUrl" maxlength="500" placeholder="/posts/..."
                                   class="inp ${not empty errors.linkUrl ? 'is-invalid' : ''}" value="<c:out value='${form.linkUrl}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.linkUrl}"/></span>
                            <span class="hint"><fmt:message key="banners.form.linkHint"/></span>
                        </div>
                    </div>
                </section>

                <section class="set">
                    <div><h3><fmt:message key="banners.form.image"/></h3><p><fmt:message key="banners.form.imageNote"/></p></div>
                    <div class="form">
                        <c:if test="${not empty form.imageUrl}">
                            <div class="fld full"><img class="img-preview wide" src="${fn:startsWith(form.imageUrl, '/') ? ctx : ''}<c:out value='${form.imageUrl}'/>" alt=""></div>
                        </c:if>
                        <div class="fld full">
                            <label for="imageFile"><fmt:message key="banners.form.upload"/></label>
                            <input type="file" id="imageFile" name="imageFile" accept="image/jpeg,image/png,image/webp,image/gif"
                                   class="inp ${not empty errors.imageFile ? 'is-invalid' : ''}">
                            <span class="invalid-feedback"><c:out value="${errors.imageFile}"/></span>
                            <span class="hint"><fmt:message key="upload.hint"/></span>
                        </div>
                        <div class="fld full">
                            <label for="imageUrl"><fmt:message key="banners.form.imageUrl"/></label>
                            <input type="text" id="imageUrl" name="imageUrl" maxlength="500" placeholder="https://..."
                                   class="inp ${not empty errors.imageUrl ? 'is-invalid' : ''}" value="<c:out value='${form.imageUrl}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.imageUrl}"/></span>
                            <span class="hint"><fmt:message key="banners.form.imageUrlHint"/></span>
                        </div>
                    </div>
                </section>

                <section class="set">
                    <div><h3><fmt:message key="banners.form.schedule"/></h3><p><fmt:message key="banners.form.scheduleNote"/></p></div>
                    <div class="form">
                        <div class="fld">
                            <label for="startAt"><fmt:message key="banners.form.start"/></label>
                            <input type="datetime-local" id="startAt" name="startAt"
                                   class="inp ${not empty errors.startAt ? 'is-invalid' : ''}" value="<c:out value='${form.startAt}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.startAt}"/></span>
                        </div>
                        <div class="fld">
                            <label for="endAt"><fmt:message key="banners.form.end"/></label>
                            <input type="datetime-local" id="endAt" name="endAt"
                                   class="inp ${not empty errors.endAt ? 'is-invalid' : ''}" value="<c:out value='${form.endAt}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.endAt}"/></span>
                            <span class="hint"><fmt:message key="banners.form.endHint"/></span>
                        </div>
                        <div class="fld">
                            <label for="sortOrder"><fmt:message key="banners.admin.order"/></label>
                            <input type="number" id="sortOrder" name="sortOrder" min="0" max="9999" step="1"
                                   class="inp ${not empty errors.sortOrder ? 'is-invalid' : ''}" value="<c:out value='${form.sortOrder}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.sortOrder}"/></span>
                            <span class="hint"><fmt:message key="banners.form.orderHint"/></span>
                        </div>
                        <div class="fld">
                            <label class="check"><input type="checkbox" name="active" value="1" ${form.active ? 'checked' : ''}> <fmt:message key="banners.form.active"/></label>
                        </div>
                    </div>
                </section>

                <div class="form-actions">
                    <a class="btn ghost" href="${ctx}/admin/banners"><fmt:message key="common.cancel"/></a>
                    <button type="submit" class="btn pri"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="${isEdit ? 'banners.form.save' : 'banners.form.create'}"/></button>
                </div>
            </form>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
