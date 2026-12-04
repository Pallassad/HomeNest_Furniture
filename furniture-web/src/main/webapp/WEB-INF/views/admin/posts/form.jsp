<%-- Form thêm / sửa bài viết (F10, STAFF và ADMIN).
     Form gửi multipart (có ảnh) nên token CSRF gửi kèm trên URL: CsrfFilter đọc
     tham số trước khi servlet nhận multipart, chỉ chắc chắn đọc được tham số trên URL. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <c:set var="isEdit" value="${not empty editing}"/>
    <title><fmt:message key="${isEdit ? 'posts.form.editTitle' : 'posts.form.addTitle'}"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="common.articles" var="crumb"/>
<c:set var="crumbHref" value="/admin/posts"/>
<fmt:message key="${isEdit ? 'posts.form.crumbEdit' : 'posts.form.crumbAdd'}" var="crumbSub"/>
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
                            <c:otherwise><fmt:message key="posts.admin.add"/></c:otherwise>
                        </c:choose>
                    </h1>
                    <c:choose>
                        <c:when test="${isEdit}"><p><fmt:message key="posts.form.editInfo"><fmt:param value="${editing.author.fullName}"/><fmt:param value="${editing.updatedAtText}"/><fmt:param value="${editing.viewCount}"/></fmt:message></p></c:when>
                        <c:otherwise><p><fmt:message key="posts.form.intro"/></p></c:otherwise>
                    </c:choose>
                </div>
                <div class="ph-act">
                    <c:if test="${isEdit and editing.published}">
                        <a class="btn" href="${ctx}/posts/${editing.slug}" target="_blank" rel="noopener"><svg class="ic"><use href="#i-eye"/></svg><fmt:message key="posts.admin.open"/></a>
                    </c:if>
                    <a class="btn" href="${ctx}/admin/posts"><svg class="ic"><use href="#i-arrow-left"/></svg><fmt:message key="posts.form.back"/></a>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <form action="${ctx}/admin/posts/${isEdit ? 'update' : 'create'}?_csrf=${sessionScope.csrfToken}" method="post"
                  enctype="multipart/form-data" novalidate class="card form-card">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <c:if test="${isEdit}"><input type="hidden" name="id" value="${editing.id}"></c:if>

                <section class="set">
                    <div><h3><fmt:message key="posts.form.content"/></h3><p><fmt:message key="posts.form.contentNote"/></p></div>
                    <div class="form">
                        <div class="fld full">
                            <label for="title"><fmt:message key="posts.form.titleLabel"/></label>
                            <input type="text" id="title" name="title" maxlength="200"
                                   class="inp ${not empty errors.title ? 'is-invalid' : ''}" value="<c:out value='${form.title}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.title}"/></span>
                        </div>
                        <div class="fld full">
                            <label for="slug"><fmt:message key="posts.form.slug"/></label>
                            <input type="text" id="slug" name="slug" maxlength="220" class="inp mono ${not empty errors.slug ? 'is-invalid' : ''}"
                                   value="<c:out value='${form.slug}'/>" placeholder="<fmt:message key='posts.form.slugPlaceholder'/>">
                            <span class="invalid-feedback"><c:out value="${errors.slug}"/></span>
                            <span class="hint"><fmt:message key="posts.form.slugHint"/></span>
                        </div>
                        <div class="fld full">
                            <label for="summary"><fmt:message key="posts.form.summary"/></label>
                            <textarea id="summary" name="summary" maxlength="500" class="inp ${not empty errors.summary ? 'is-invalid' : ''}"><c:out value="${form.summary}"/></textarea>
                            <span class="invalid-feedback"><c:out value="${errors.summary}"/></span>
                            <span class="hint"><fmt:message key="posts.form.summaryHint"/></span>
                        </div>
                        <div class="fld full">
                            <label for="content"><fmt:message key="posts.form.body"/></label>
                            <textarea id="content" name="content" rows="18" class="inp mono post-body ${not empty errors.content ? 'is-invalid' : ''}"><c:out value="${form.content}"/></textarea>
                            <span class="invalid-feedback"><c:out value="${errors.content}"/></span>
                            <span class="hint"><fmt:message key="posts.form.bodyHint"/></span>
                        </div>
                    </div>
                </section>

                <section class="set">
                    <div><h3><fmt:message key="posts.form.image"/></h3><p><fmt:message key="posts.form.imageNote"/></p></div>
                    <div class="form">
                        <c:if test="${not empty form.thumbnail}">
                            <div class="fld full"><img class="img-preview" src="${fn:startsWith(form.thumbnail, '/') ? ctx : ''}<c:out value='${form.thumbnail}'/>" alt=""></div>
                        </c:if>
                        <div class="fld full">
                            <label for="thumbnailFile"><fmt:message key="posts.form.upload"/></label>
                            <input type="file" id="thumbnailFile" name="thumbnailFile" accept="image/jpeg,image/png,image/webp,image/gif"
                                   class="inp ${not empty errors.thumbnailFile ? 'is-invalid' : ''}">
                            <span class="invalid-feedback"><c:out value="${errors.thumbnailFile}"/></span>
                            <span class="hint"><fmt:message key="upload.hint"/></span>
                        </div>
                        <div class="fld full">
                            <label for="thumbnail"><fmt:message key="posts.form.imageUrl"/></label>
                            <input type="text" id="thumbnail" name="thumbnail" maxlength="500" placeholder="https://..."
                                   class="inp ${not empty errors.thumbnail ? 'is-invalid' : ''}" value="<c:out value='${form.thumbnail}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.thumbnail}"/></span>
                            <span class="hint"><fmt:message key="posts.form.imageUrlHint"/></span>
                        </div>
                    </div>
                </section>

                <section class="set">
                    <div><h3><fmt:message key="posts.form.publish"/></h3><p><fmt:message key="posts.form.publishNote"/></p></div>
                    <div class="form">
                        <div class="fld">
                            <label for="status"><fmt:message key="common.status"/></label>
                            <select id="status" name="status" class="inp">
                                <c:forEach var="st" items="${statuses}">
                                    <option value="${st}" ${form.status == st ? 'selected' : ''}><fmt:message key="posts.status.${st}"/></option>
                                </c:forEach>
                            </select>
                            <c:if test="${isEdit and not empty editing.publishedAtText}">
                                <span class="hint"><fmt:message key="posts.form.publishedOn"><fmt:param value="${editing.publishedAtText}"/></fmt:message></span>
                            </c:if>
                        </div>
                    </div>
                </section>

                <div class="form-actions">
                    <a class="btn ghost" href="${ctx}/admin/posts"><fmt:message key="common.cancel"/></a>
                    <button type="submit" class="btn pri"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="${isEdit ? 'posts.form.save' : 'posts.form.create'}"/></button>
                </div>
            </form>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
