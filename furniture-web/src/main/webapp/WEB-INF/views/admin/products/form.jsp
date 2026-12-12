<%-- Form thêm / sửa sản phẩm (F2 – Nguyễn Văn Đăng).
     Khi sửa: thêm 2 phần Biến thể (SKU, giá; tồn kho chỉ đổi qua phiếu nhập) và Ảnh (1 ảnh đại diện).
     10/12 (@huy): ô chọn ảnh nhận mọi kiểu ảnh (accept image/*), server lọc kiểu. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/inventory.css" rel="stylesheet">
    <c:set var="isEdit" value="${not empty product}"/>
    <title><fmt:message key="${isEdit ? 'product.form.editTitle' : 'product.form.addTitle'}"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="common.products" var="crumb"/>
<c:set var="crumbHref" value="/admin/products"/>
<fmt:message key="${isEdit ? 'showroom.form.crumbEdit' : 'showroom.form.crumbAdd'}" var="crumbSub"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <div class="ph">
                <div>
                    <h1><c:choose><c:when test="${isEdit}"><c:out value="${product.name}"/></c:when><c:otherwise><fmt:message key="product.admin.add"/></c:otherwise></c:choose></h1>
                    <c:if test="${isEdit}">
                        <div class="meta">
                            <span class="st ${product.active ? 'good' : 'warning'}"><fmt:message key="catalog.status.${product.status}"/></span>
                            <span class="mono"><c:out value="${product.slug}"/></span>
                            <span><fmt:message key="product.stock"/>&#32;<b>${product.totalStock}</b></span>
                        </div>
                    </c:if>
                </div>
                <div class="ph-act">
                    <c:if test="${isEdit and product.active}"><a class="btn" href="${ctx}/products/${product.slug}" target="_blank" rel="noopener"><svg class="ic"><use href="#i-eye"/></svg><fmt:message key="shop.viewOnStore"/></a></c:if>
                    <a class="btn" href="${ctx}/admin/products"><svg class="ic"><use href="#i-arrow-left"/></svg><fmt:message key="showroom.form.back"/></a>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <%-- ===== Thông tin chung ===== --%>
            <form action="${ctx}/admin/products/${isEdit ? 'update' : 'create'}" method="post" novalidate class="card form-card">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <c:if test="${isEdit}"><input type="hidden" name="id" value="${product.id}"></c:if>

                <section class="set">
                    <div><h3><fmt:message key="product.form.info"/></h3><p><fmt:message key="product.form.infoNote"/></p></div>
                    <div class="form">
                        <div class="fld full">
                            <label for="name"><fmt:message key="product.form.name"/></label>
                            <input type="text" id="name" name="name" maxlength="200" class="inp ${not empty errors.name ? 'is-invalid' : ''}" value="<c:out value='${form.name}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.name}"/></span>
                        </div>
                        <div class="fld">
                            <label for="categoryId"><fmt:message key="product.form.category"/></label>
                            <select id="categoryId" name="categoryId" class="inp ${not empty errors.categoryId ? 'is-invalid' : ''}">
                                <option value=""><fmt:message key="product.form.pickCategory"/></option>
                                <c:forEach var="c" items="${categories}">
                                    <option value="${c.id}" ${form.categoryId == c.id ? 'selected' : ''}><c:if test="${not empty c.parent}">&#160;&#160;└ </c:if><c:out value="${c.name}"/></option>
                                </c:forEach>
                            </select>
                            <span class="invalid-feedback"><c:out value="${errors.categoryId}"/></span>
                        </div>
                        <div class="fld">
                            <label for="brandId"><fmt:message key="product.form.brand"/></label>
                            <select id="brandId" name="brandId" class="inp ${not empty errors.brandId ? 'is-invalid' : ''}">
                                <option value=""><fmt:message key="product.form.noBrand"/></option>
                                <c:forEach var="b" items="${brands}"><option value="${b.id}" ${form.brandId == b.id ? 'selected' : ''}><c:out value="${b.name}"/></option></c:forEach>
                            </select>
                            <span class="invalid-feedback"><c:out value="${errors.brandId}"/></span>
                        </div>
                        <div class="fld">
                            <label for="style"><fmt:message key="product.form.style"/></label>
                            <input type="text" id="style" name="style" maxlength="50" list="styleList" class="inp ${not empty errors.style ? 'is-invalid' : ''}" value="<c:out value='${form.style}'/>">
                            <datalist id="styleList"><option value="Bắc Âu"><option value="Hiện đại"><option value="Indochine"><option value="Tối giản"><option value="Cổ điển"><option value="Công nghiệp"></datalist>
                            <span class="invalid-feedback"><c:out value="${errors.style}"/></span>
                        </div>
                        <div class="fld">
                            <label for="warrantyMonths"><fmt:message key="product.form.warranty"/></label>
                            <input type="number" id="warrantyMonths" name="warrantyMonths" min="0" max="120" class="inp ${not empty errors.warrantyMonths ? 'is-invalid' : ''}" value="<c:out value='${form.warrantyMonths}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.warrantyMonths}"/></span>
                            <span class="hint"><fmt:message key="product.form.warrantyHint"/></span>
                        </div>
                        <div class="fld full">
                            <label for="description"><fmt:message key="product.form.description"/></label>
                            <textarea id="description" name="description" rows="5" class="inp"><c:out value="${form.description}"/></textarea>
                        </div>
                    </div>
                </section>

                <section class="set">
                    <div><h3><fmt:message key="product.form.spaces"/></h3><p><fmt:message key="product.form.spacesNote"/></p></div>
                    <div>
                        <div class="inv-checks">
                            <c:forEach var="sp" items="${spaces}">
                                <label><input type="checkbox" name="spaceIds" value="${sp.id}" ${form.spaceIds.contains(sp.id) ? 'checked' : ''}><c:out value="${sp.name}"/>&#32;<span class="muted">(<fmt:message key="catalog.group.${sp.spaceGroup}"/>)</span></label>
                            </c:forEach>
                            <c:if test="${empty spaces}"><span class="muted"><fmt:message key="product.form.noSpaces"/></span></c:if>
                        </div>
                        <span class="invalid-feedback" style="display:block"><c:out value="${errors.spaceIds}"/></span>
                        <div class="fld" style="margin-top:16px;max-width:240px">
                            <label for="status"><fmt:message key="common.status"/></label>
                            <select id="status" name="status" class="inp">
                                <c:forEach var="st" items="${['ACTIVE','HIDDEN']}"><option value="${st}" ${form.status == st ? 'selected' : ''}><fmt:message key="catalog.status.${st}"/></option></c:forEach>
                            </select>
                            <span class="hint"><fmt:message key="product.form.statusHint"/></span>
                        </div>
                    </div>
                </section>

                <div class="form-actions">
                    <a class="btn ghost" href="${ctx}/admin/products"><fmt:message key="common.cancel"/></a>
                    <button type="submit" class="btn pri"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="${isEdit ? 'showroom.form.save' : 'product.form.createNext'}"/></button>
                </div>
            </form>

            <c:if test="${isEdit}">
                <%-- ===== Biến thể ===== --%>
                <div class="card form-card" id="variants" style="margin-top:16px">
                    <div class="card-h"><div><h3><fmt:message key="product.variants"/></h3><div class="sub"><fmt:message key="product.variant.note"/></div></div></div>
                    <div class="tbl-wrap" style="margin-top:10px">
                        <table class="tbl">
                            <thead><tr>
                                <th>SKU</th><th><fmt:message key="product.variant.attrs"/></th>
                                <th class="right"><fmt:message key="product.price"/></th><th class="right"><fmt:message key="product.stock"/></th>
                                <th><fmt:message key="common.status"/></th><th class="act"><span class="sr-only"><fmt:message key="users.actions"/></span></th>
                            </tr></thead>
                            <tbody>
                            <c:forEach var="v" items="${product.variants}">
                                <tr class="${v.active ? '' : 'locked'}">
                                    <td class="mono"><b><c:out value="${v.sku}"/></b></td>
                                    <td><c:out value="${empty v.label ? '—' : v.label}"/></td>
                                    <td class="right num"><fmt:formatNumber value="${v.price}" maxFractionDigits="0"/> ₫</td>
                                    <td class="right num ${v.stock == 0 ? 'low' : ''}">${v.stock}</td>
                                    <td><span class="st ${v.active ? 'good' : 'warning'}"><fmt:message key="catalog.status.${v.status}"/></span></td>
                                    <td class="act">
                                        <div class="inv-actions">
                                            <a class="btn sm" href="${ctx}/admin/products/edit?id=${product.id}&amp;variant=${v.id}#variants"><fmt:message key="product.admin.edit"/></a>
                                            <form action="${ctx}/admin/products/variant-toggle" method="post">
                                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                <input type="hidden" name="id" value="${v.id}">
                                                <input type="hidden" name="productId" value="${product.id}">
                                                <button type="submit" class="btn sm ghost"><fmt:message key="${v.active ? 'common.hide' : 'common.show'}"/></button>
                                            </form>
                                        </div>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty product.variants}"><tr><td colspan="6"><div class="empty"><b><fmt:message key="product.variant.empty"/></b><fmt:message key="product.variant.emptyHint"/></div></td></tr></c:if>
                            </tbody>
                        </table>
                    </div>

                    <c:set var="vEdit" value="${not empty variantForm.id}"/>
                    <form action="${ctx}/admin/products/variant" method="post" novalidate>
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                        <input type="hidden" name="productId" value="${product.id}">
                        <c:if test="${vEdit}"><input type="hidden" name="variantId" value="${variantForm.id}"></c:if>
                        <section class="set">
                            <div><h3><fmt:message key="${vEdit ? 'product.variant.editTitle' : 'product.variant.addTitle'}"/></h3><p><fmt:message key="product.variant.formNote"/></p></div>
                            <div class="form">
                                <div class="fld">
                                    <label for="sku">SKU *</label>
                                    <input type="text" id="sku" name="sku" maxlength="50" class="inp mono ${not empty vErrors.sku ? 'is-invalid' : ''}" value="<c:out value='${variantForm.sku}'/>" placeholder="SOFA-NORD-XAM">
                                    <span class="invalid-feedback"><c:out value="${vErrors.sku}"/></span>
                                </div>
                                <div class="fld">
                                    <label for="price"><fmt:message key="product.variant.price"/></label>
                                    <input type="text" id="price" name="price" inputmode="numeric" class="inp ${not empty vErrors.price ? 'is-invalid' : ''}" value="<c:out value='${variantForm.price}'/>" placeholder="12500000">
                                    <span class="invalid-feedback"><c:out value="${vErrors.price}"/></span>
                                </div>
                                <div class="fld">
                                    <label for="color"><fmt:message key="product.variant.color"/></label>
                                    <input type="text" id="color" name="color" maxlength="50" class="inp ${not empty vErrors.attrs ? 'is-invalid' : ''}" value="<c:out value='${variantForm.color}'/>">
                                </div>
                                <div class="fld">
                                    <label for="material"><fmt:message key="product.variant.material"/></label>
                                    <input type="text" id="material" name="material" maxlength="100" class="inp ${not empty vErrors.attrs ? 'is-invalid' : ''}" value="<c:out value='${variantForm.material}'/>">
                                    <span class="invalid-feedback"><c:out value="${vErrors.attrs}"/></span>
                                </div>
                                <%-- 04/12 (Claude): kích thước tách 3 ô dài / ngang / cao (cm) cho không gian 3D --%>
                                <c:forEach var="dim" items="${['length','width','height']}">
                                <div class="fld">
                                    <label for="${dim}"><fmt:message key="product.variant.${dim}"/></label>
                                    <input type="number" id="${dim}" name="${dim}" min="1" max="10000" step="1" inputmode="numeric" class="inp ${not empty vErrors[dim] ? 'is-invalid' : ''}" value="<c:out value='${variantForm[dim]}'/>" placeholder="cm">
                                    <span class="invalid-feedback"><c:out value="${vErrors[dim]}"/></span>
                                </div>
                                </c:forEach>
                                <div class="fld">
                                    <label for="vstatus"><fmt:message key="common.status"/></label>
                                    <select id="vstatus" name="vstatus" class="inp">
                                        <c:forEach var="st" items="${['ACTIVE','HIDDEN']}"><option value="${st}" ${variantForm.status == st ? 'selected' : ''}><fmt:message key="catalog.status.${st}"/></option></c:forEach>
                                    </select>
                                </div>
                            </div>
                        </section>
                        <div class="form-actions">
                            <c:choose>
                                <c:when test="${vEdit}"><a class="btn ghost" href="${ctx}/admin/products/edit?id=${product.id}#variants"><fmt:message key="common.cancel"/></a></c:when>
                                <c:otherwise><span></span></c:otherwise>
                            </c:choose>
                            <button type="submit" class="btn pri"><svg class="ic"><use href="#i-${vEdit ? 'check' : 'plus'}"/></svg><fmt:message key="${vEdit ? 'showroom.form.save' : 'product.variant.add'}"/></button>
                        </div>
                    </form>
                </div>

                <%-- ===== Ảnh ===== --%>
                <div class="card form-card" id="images" style="margin-top:16px">
                    <div class="card-h"><div><h3><fmt:message key="product.image.title"/></h3><div class="sub"><fmt:message key="product.image.note"/></div></div></div>
                    <div class="card-b">
                        <div class="inv-gallery">
                            <c:forEach var="img" items="${product.images}">
                                <figure>
                                    <img src="${fn:startsWith(img.url, '/') ? ctx : ''}<c:out value='${img.url}'/>" alt="" loading="lazy">
                                    <figcaption>
                                        <c:choose>
                                            <c:when test="${img.primary}"><span class="tag blue"><fmt:message key="product.image.primary"/></span></c:when>
                                            <c:otherwise>
                                                <form action="${ctx}/admin/products/image-primary" method="post">
                                                    <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                                    <input type="hidden" name="id" value="${img.id}">
                                                    <input type="hidden" name="productId" value="${product.id}">
                                                    <button type="submit" class="btn sm"><fmt:message key="product.image.setPrimary"/></button>
                                                </form>
                                            </c:otherwise>
                                        </c:choose>
                                        <form action="${ctx}/admin/products/image-delete" method="post">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${img.id}">
                                            <input type="hidden" name="productId" value="${product.id}">
                                            <button type="submit" class="btn sm ghost" aria-label="<fmt:message key='catalog.delete'/>" data-confirm="<fmt:message key='product.image.confirmDelete'/>" data-confirm-ok="<fmt:message key='catalog.delete'/>"><svg class="ic"><use href="#i-x"/></svg></button>
                                        </form>
                                    </figcaption>
                                </figure>
                            </c:forEach>
                        </div>
                        <c:if test="${empty product.images}"><p class="muted"><fmt:message key="product.image.empty"/></p></c:if>
                        <%-- multipart: token CSRF gửi cả trên URL để CsrfFilter luôn đọc được --%>
                        <form action="${ctx}/admin/products/image-add?_csrf=${sessionScope.csrfToken}" method="post" enctype="multipart/form-data" class="form">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="productId" value="${product.id}">
                            <div class="fld">
                                <label for="imageFile"><fmt:message key="product.image.file"/></label>
                                <input type="file" id="imageFile" name="imageFile" accept="image/*" multiple class="inp">
                                <span class="hint"><fmt:message key="product.image.fileHint"/></span>
                            </div>
                            <div class="fld">
                                <label for="imageUrl"><fmt:message key="product.image.orUrl"/></label>
                                <input type="text" id="imageUrl" name="imageUrl" maxlength="500" class="inp" placeholder="<fmt:message key='showroom.form.imagePlaceholder'/>">
                            </div>
                            <div class="fld full"><button type="submit" class="btn" style="justify-self:start"><svg class="ic"><use href="#i-upload"/></svg><fmt:message key="product.image.add"/></button></div>
                        </form>
                    </div>
                </div>
            </c:if>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
