<%-- Form thêm / sửa địa chỉ (2 cấp: tỉnh/thành -> phường/xã/đặc khu, theo NQ 202/2025/QH15).
     Danh sách tỉnh và phường của tỉnh đang chọn do Servlet in sẵn (dùng được cả khi tắt JS);
     address-form.js nạp lại ô phường khi đổi tỉnh (từ /data/vn-admin.json),
     address-map.js vẽ bản đồ minh họa (Leaflet + Nominatim), lỗi thì tự ẩn. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/vendor/leaflet/leaflet.css" rel="stylesheet">
    <title><fmt:message key="${editing ? 'account.addressForm.editTitle' : 'account.addressForm.newTitle'}"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<main class="wrap account">
    <%@ include file="/WEB-INF/views/account/_nav.jspf" %>

    <section class="acc-main">
        <div class="acc-head">
            <a href="${ctx}/account/addresses" class="u small"><fmt:message key="account.addressForm.back"/></a>
            <h1><fmt:message key="${editing ? 'account.addressForm.editTitle' : 'account.addressForm.newTitle'}"/></h1>
            <p class="grey"><fmt:message key="account.addressForm.lead"/></p>
        </div>

        <%@ include file="/WEB-INF/views/common/flash.jspf" %>

        <form class="acc-card" id="addressForm" action="${ctx}/account/addresses/${editing ? 'update' : 'create'}" method="post" novalidate>
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <c:if test="${editing}"><input type="hidden" name="id" value="${form.id}"></c:if>
            <c:if test="${not empty next}"><input type="hidden" name="next" value="<c:out value='${next}'/>"></c:if>

            <div class="fields">
                <div class="field">
                    <label for="receiver"><fmt:message key="account.address.receiver"/></label>
                    <input type="text" id="receiver" name="receiver" maxlength="100" autocomplete="name"
                           class="input ${not empty errors.receiver ? 'is-invalid' : ''}" value="<c:out value='${form.receiver}'/>">
                    <span class="invalid-feedback"><c:out value="${errors.receiver}"/></span>
                </div>
                <div class="field">
                    <label for="phone"><fmt:message key="account.address.phone"/></label>
                    <input type="tel" id="phone" name="phone" maxlength="20" autocomplete="tel" inputmode="tel" placeholder="0912 345 678"
                           class="input ${not empty errors.phone ? 'is-invalid' : ''}" value="<c:out value='${form.phone}'/>">
                    <span class="invalid-feedback"><c:out value="${errors.phone}"/></span>
                    <span class="hint"><fmt:message key="account.phoneHint"/></span>
                </div>
                <div class="field">
                    <label for="province"><fmt:message key="account.address.province"/></label>
                    <select id="province" name="province" class="input ${not empty errors.province ? 'is-invalid' : ''}"
                            data-province-select data-ward-target="ward" data-src="${ctx}/data/vn-admin.json">
                        <option value=""><fmt:message key="account.address.pickProvince"/></option>
                        <c:forEach var="p" items="${provinces}">
                            <option value="<c:out value='${p}'/>" ${p == form.province ? 'selected' : ''}><c:out value="${p}"/></option>
                        </c:forEach>
                    </select>
                    <span class="invalid-feedback"><c:out value="${errors.province}"/></span>
                </div>
                <div class="field">
                    <label for="ward"><fmt:message key="account.address.ward"/></label>
                    <select id="ward" name="ward" class="input ${not empty errors.ward ? 'is-invalid' : ''}">
                        <option value=""><fmt:message key="account.address.pickWard"/></option>
                        <c:forEach var="w" items="${wards}">
                            <option value="<c:out value='${w}'/>" ${w == form.ward ? 'selected' : ''}><c:out value="${w}"/></option>
                        </c:forEach>
                    </select>
                    <span class="invalid-feedback"><c:out value="${errors.ward}"/></span>
                </div>
                <div class="field full">
                    <label for="detail"><fmt:message key="account.address.detail"/></label>
                    <input type="text" id="detail" name="detail" maxlength="255" autocomplete="address-line1"
                           placeholder="<fmt:message key='account.address.detailPlaceholder'/>"
                           class="input ${not empty errors.detail ? 'is-invalid' : ''}" value="<c:out value='${form.detail}'/>">
                    <span class="invalid-feedback"><c:out value="${errors.detail}"/></span>
                </div>

                <%-- Bản đồ chỉ để minh họa: không lưu tọa độ. Mặc định ẩn, address-map.js hiện khi tìm được vị trí. --%>
                <div class="field full addr-map-box" data-map-box hidden>
                    <div class="addr-map" data-address-map data-address-form="addressForm"></div>
                    <p class="hint" data-map-note></p>
                </div>

                <c:choose>
                    <c:when test="${defaultLocked}">
                        <%-- Luôn phải có 1 địa chỉ mặc định nên không cho bỏ tích --%>
                        <label class="check field full" for="defaultAddress">
                            <input type="checkbox" id="defaultAddress" name="defaultAddress" value="1" checked disabled>
                            <span><fmt:message key="account.address.setDefault"/><br><small class="grey"><fmt:message key="${firstAddress ? 'account.address.firstIsDefault' : 'account.address.defaultLocked'}"/></small></span>
                        </label>
                    </c:when>
                    <c:otherwise>
                        <label class="check field full" for="defaultAddress">
                            <input type="checkbox" id="defaultAddress" name="defaultAddress" value="1" ${form.defaultAddress ? 'checked' : ''}>
                            <span><fmt:message key="account.address.setDefault"/></span>
                        </label>
                    </c:otherwise>
                </c:choose>
            </div>

            <div class="acc-actions">
                <button type="submit" class="btn btn-ink"><fmt:message key="account.address.save"/></button>
                <a href="${ctx}/account/addresses" class="btn btn-line"><fmt:message key="common.cancel"/></a>
            </div>
        </form>
    </section>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
<script src="${ctx}/assets/js/address-form.js"></script>
<script src="${ctx}/assets/vendor/leaflet/leaflet.js"></script>
<script src="${ctx}/assets/js/address-map.js"></script>
</body>
</html>
