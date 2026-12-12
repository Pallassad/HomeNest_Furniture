<%-- Form thêm / sửa bài viết (F10, STAFF và ADMIN).
     Form gửi multipart (có ảnh) nên token CSRF gửi kèm trên URL: CsrfFilter đọc
     tham số trước khi servlet nhận multipart, chỉ chắc chắn đọc được tham số trên URL.
     10/12 (@vy): ô nội dung là trình soạn Quill (post-editor.js); textarea giữ làm dự phòng khi tắt JS. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/vendor/quill/quill.snow.css" rel="stylesheet">
    <link href="${ctx}/assets/css/post-editor.css" rel="stylesheet">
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
                        <c:when test="${isEdit}"><p><fmt:message key="posts.form.editInfo"><fmt:param value="${fn:escapeXml(editing.author.fullName)}"/><fmt:param value="${editing.updatedAtText}"/><fmt:param value="${editing.viewCount}"/></fmt:message></p></c:when>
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
                            <div id="postEditor" class="post-editor ${not empty errors.content ? 'is-invalid' : ''}" hidden
                                 data-ctx="${ctx}" data-upload="${ctx}/admin/posts/upload-image?_csrf=${sessionScope.csrfToken}"
                                 data-t-placeholder="<fmt:message key='posts.editor.placeholder'/>"
                                 data-t-h2="<fmt:message key='posts.editor.h2'/>"
                                 data-t-h3="<fmt:message key='posts.editor.h3'/>"
                                 data-t-bold="<fmt:message key='posts.editor.bold'/>"
                                 data-t-italic="<fmt:message key='posts.editor.italic'/>"
                                 data-t-underline="<fmt:message key='posts.editor.underline'/>"
                                 data-t-bullet="<fmt:message key='posts.editor.bullet'/>"
                                 data-t-ordered="<fmt:message key='posts.editor.ordered'/>"
                                 data-t-quote="<fmt:message key='posts.editor.quote'/>"
                                 data-t-link="<fmt:message key='posts.editor.link'/>"
                                 data-t-image="<fmt:message key='posts.editor.image'/>"
                                 data-t-clean="<fmt:message key='posts.editor.clean'/>"
                                 data-t-linkenter="<fmt:message key='posts.editor.linkEnter'/>"
                                 data-t-linkvisit="<fmt:message key='posts.editor.linkVisit'/>"
                                 data-t-linksave="<fmt:message key='posts.editor.linkSave'/>"
                                 data-t-linkedit="<fmt:message key='posts.editor.linkEdit'/>"
                                 data-t-linkremove="<fmt:message key='posts.editor.linkRemove'/>"
                                 data-t-uploading="<fmt:message key='posts.editor.uploading'/>"
                                 data-t-uploadfailed="<fmt:message key='posts.editor.uploadFailed'/>"
                                 data-t-imageskipped="<fmt:message key='posts.editor.imageSkipped'/>"
                                 data-t-legacytable="<fmt:message key='posts.editor.legacyTable'/>"></div>
                            <textarea id="content" name="content" rows="18" class="inp mono post-body ${not empty errors.content ? 'is-invalid' : ''}"><c:out value="${form.content}"/></textarea>
                            <span class="invalid-feedback"><c:out value="${errors.content}"/></span>
                            <span class="editor-status" id="editorStatus" aria-live="polite"></span>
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
                            <input type="file" id="thumbnailFile" name="thumbnailFile" accept="image/*"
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
                    <div><h3><fmt:message key="posts.form.links"/></h3><p><fmt:message key="posts.form.linksNote"/></p></div>
                    <div class="form">
                        <div class="fld full">
                            <label for="spaceId"><fmt:message key="posts.form.space"/></label>
                            <select id="spaceId" name="spaceId" class="inp ${not empty errors.spaceId ? 'is-invalid' : ''}">
                                <option value=""><fmt:message key="posts.form.noSpace"/></option>
                                <c:forEach var="g" items="${['HOME','OFFICE','RESTAURANT']}">
                                    <optgroup label="<fmt:message key='catalog.group.${g}'/>">
                                        <c:forEach var="sp" items="${spaces}">
                                            <c:if test="${sp.spaceGroup == g}"><option value="${sp.id}" ${form.spaceId == sp.id ? 'selected' : ''}><c:out value="${sp.name}"/></option></c:if>
                                        </c:forEach>
                                    </optgroup>
                                </c:forEach>
                            </select>
                            <span class="invalid-feedback"><c:out value="${errors.spaceId}"/></span>
                        </div>
                        <div class="fld full">
                            <label for="productSearch"><fmt:message key="posts.form.products"/></label>
                            <div id="postProducts" class="pick" data-max="${maxProducts}" data-url="${ctx}/admin/posts/products"
                                 data-limit="<fmt:message key='posts.form.productLimit'><fmt:param value='${maxProducts}'/></fmt:message>"
                                 data-empty="<fmt:message key='posts.form.productEmpty'/>"
                                 data-remove="<fmt:message key='posts.form.productRemove'/>">
                                <input type="search" id="productSearch" autocomplete="off" class="inp ${not empty errors.productIds ? 'is-invalid' : ''}"
                                       placeholder="<fmt:message key='posts.form.productSearch'/>">
                                <ul class="pick-results" hidden></ul>
                                <ul class="pick-list">
                                    <c:forEach var="pr" items="${picked}">
                                        <li class="pick-chip ${visibleIds.contains(pr.id) ? '' : 'is-hidden'}">
                                            <input type="hidden" name="productIds" value="${pr.id}">
                                            <c:if test="${not empty pr.primaryImageUrl}"><img src="${fn:startsWith(pr.primaryImageUrl, '/') ? ctx : ''}<c:out value='${pr.primaryImageUrl}'/>" alt=""></c:if>
                                            <span><c:out value="${pr.name}"/></span>
                                            <c:if test="${not visibleIds.contains(pr.id)}"><em><fmt:message key="posts.form.productHidden"/></em></c:if>
                                            <button type="button" aria-label="<fmt:message key='posts.form.productRemove'/>">&times;</button>
                                        </li>
                                    </c:forEach>
                                </ul>
                            </div>
                            <span class="invalid-feedback"><c:out value="${errors.productIds}"/></span>
                            <span class="hint"><fmt:message key="posts.form.productHint"><fmt:param value="${maxProducts}"/></fmt:message></span>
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
<script src="${ctx}/assets/vendor/quill/quill.js"></script>
<script src="${ctx}/assets/js/post-editor.js"></script>
<script src="${ctx}/assets/js/post-form.js"></script>
</body>
</html>
