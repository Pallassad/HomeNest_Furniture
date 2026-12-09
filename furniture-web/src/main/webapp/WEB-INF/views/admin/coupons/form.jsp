<%-- Form thêm / sửa mã giảm giá (F5 – Nguyễn Sĩ Minh Nhật). Chỉ ADMIN vào được. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <c:set var="isEdit" value="${not empty editing}"/>
    <title><fmt:message key="${isEdit ? 'coupon.form.editTitle' : 'coupon.admin.add'}"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="common.coupons" var="crumb"/>
<c:set var="crumbHref" value="/admin/coupons"/>
<fmt:message key="${isEdit ? 'showroom.form.crumbEdit' : 'showroom.form.crumbAdd'}" var="crumbSub"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <div class="ph">
                <div>
                    <h1><c:choose><c:when test="${isEdit}"><span class="mono"><c:out value="${editing.code}"/></span></c:when><c:otherwise><fmt:message key="coupon.admin.add"/></c:otherwise></c:choose></h1>
                    <c:if test="${isEdit}"><p><fmt:message key="coupon.form.usedInfo"><fmt:param value="${editing.usedCount}"/><fmt:param value="${editing.usageLimit}"/></fmt:message></p></c:if>
                </div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/admin/coupons"><svg class="ic"><use href="#i-arrow-left"/></svg><fmt:message key="showroom.form.back"/></a>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <form action="${ctx}/admin/coupons/${isEdit ? 'update' : 'create'}" method="post" novalidate class="card form-card">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <c:if test="${isEdit}"><input type="hidden" name="id" value="${editing.id}"></c:if>

                <section class="set">
                    <div><h3><fmt:message key="coupon.form.info"/></h3><p><fmt:message key="coupon.form.infoNote"/></p></div>
                    <div class="form">
                        <div class="fld">
                            <label for="code"><fmt:message key="coupon.code"/></label>
                            <input type="text" id="code" name="code" maxlength="30" class="inp mono ${not empty errors.code ? 'is-invalid' : ''}" style="text-transform:uppercase" value="<c:out value='${form.code}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.code}"/></span>
                            <span class="hint"><fmt:message key="coupon.form.codeHint"/></span>
                        </div>
                        <div class="fld">
                            <label for="owner"><fmt:message key="coupon.form.owner"/></label>
                            <input type="text" id="owner" name="owner" maxlength="255" class="inp ${not empty errors.owner ? 'is-invalid' : ''}" value="<c:out value='${form.owner}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.owner}"/></span>
                            <span class="hint"><fmt:message key="coupon.form.ownerHint"/></span>
                        </div>
                        <div class="fld full">
                            <label for="description"><fmt:message key="coupon.form.description"/></label>
                            <input type="text" id="description" name="description" maxlength="255" class="inp ${not empty errors.description ? 'is-invalid' : ''}" value="<c:out value='${form.description}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.description}"/></span>
                        </div>
                    </div>
                </section>

                <section class="set">
                    <div><h3><fmt:message key="coupon.discount"/></h3><p><fmt:message key="coupon.form.discountNote"/></p></div>
                    <div class="form">
                        <div class="fld">
                            <label for="type"><fmt:message key="coupon.form.type"/></label>
                            <select id="type" name="type" class="inp ${not empty errors.type ? 'is-invalid' : ''}">
                                <c:forEach var="t" items="${['PERCENT','AMOUNT']}"><option value="${t}" ${form.type == t ? 'selected' : ''}><fmt:message key="coupon.type.${t}"/></option></c:forEach>
                            </select>
                            <span class="invalid-feedback"><c:out value="${errors.type}"/></span>
                        </div>
                        <div class="fld">
                            <label for="value"><fmt:message key="coupon.form.value"/></label>
                            <input type="text" id="value" name="value" inputmode="numeric" maxlength="20" class="inp num ${not empty errors.value ? 'is-invalid' : ''}" value="<c:out value='${form.value}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.value}"/></span>
                            <span class="hint"><fmt:message key="coupon.form.valueHint"/></span>
                        </div>
                        <div class="fld">
                            <label for="maxDiscount"><fmt:message key="coupon.form.maxDiscount"/></label>
                            <input type="text" id="maxDiscount" name="maxDiscount" inputmode="numeric" maxlength="20" class="inp num ${not empty errors.maxDiscount ? 'is-invalid' : ''}" value="<c:out value='${form.maxDiscount}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.maxDiscount}"/></span>
                            <span class="hint"><fmt:message key="coupon.form.maxHint"/></span>
                        </div>
                        <div class="fld">
                            <label for="minOrder"><fmt:message key="coupon.minOrder"/></label>
                            <input type="text" id="minOrder" name="minOrder" inputmode="numeric" maxlength="20" class="inp num ${not empty errors.minOrder ? 'is-invalid' : ''}" value="<c:out value='${form.minOrder}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.minOrder}"/></span>
                        </div>
                    </div>
                </section>

                <section class="set">
                    <div><h3><fmt:message key="coupon.form.limits"/></h3><p><fmt:message key="coupon.form.limitsNote"/></p></div>
                    <div class="form">
                        <div class="fld">
                            <label for="startAt"><fmt:message key="banners.form.start"/></label>
                            <input type="datetime-local" id="startAt" name="startAt" class="inp ${not empty errors.startAt ? 'is-invalid' : ''}" value="<c:out value='${form.startAt}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.startAt}"/></span>
                        </div>
                        <div class="fld">
                            <label for="endAt"><fmt:message key="coupon.form.end"/></label>
                            <input type="datetime-local" id="endAt" name="endAt" class="inp ${not empty errors.endAt ? 'is-invalid' : ''}" value="<c:out value='${form.endAt}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.endAt}"/></span>
                        </div>
                        <div class="fld">
                            <label for="usageLimit"><fmt:message key="coupon.form.usageLimit"/></label>
                            <input type="number" id="usageLimit" name="usageLimit" min="1" class="inp num ${not empty errors.usageLimit ? 'is-invalid' : ''}" value="<c:out value='${form.usageLimit}'/>">
                            <span class="invalid-feedback"><c:out value="${errors.usageLimit}"/></span>
                        </div>
                        <div class="fld full">
                            <label class="check"><input type="checkbox" name="active" value="1" ${form.active ? 'checked' : ''}> <fmt:message key="coupon.form.active"/></label>
                        </div>
                    </div>
                </section>

                <div class="form-actions">
                    <a class="btn ghost" href="${ctx}/admin/coupons"><fmt:message key="common.cancel"/></a>
                    <button type="submit" class="btn pri"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="${isEdit ? 'showroom.form.save' : 'coupon.admin.add'}"/></button>
                </div>
            </form>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
