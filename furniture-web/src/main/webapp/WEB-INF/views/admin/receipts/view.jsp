<%-- Chi tiết phiếu nhập (F4 – Nguyễn Văn Đăng).
     DRAFT: người lập / ADMIN sửa, hủy; chỉ ADMIN duyệt (UC25, cộng tồn kho). Mọi trạng thái đều in được.
     10/12 (@huy): tên / mã người dùng nhập trong fmt:param bọc fn:escapeXml (chống XSS). --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/admin/_head.jspf" %>
    <link href="${ctx}/assets/css/inventory.css" rel="stylesheet">
    <title><c:out value="${receipt.code}"/> · <fmt:message key="nav.stockReceipts"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/admin/_icons.jspf" %>
<fmt:message key="receipt.crumb" var="crumb"/>
<c:set var="crumbHref" value="/admin/stock-receipts"/>
<c:set var="crumbSub" value="${receipt.code}"/>
<c:set var="stCls" value="${receipt.status == 'CONFIRMED' ? 'good' : receipt.status == 'DRAFT' ? 'warning' : 'critical'}"/>
<div class="app" id="app">
    <%@ include file="/WEB-INF/views/admin/_sidebar.jspf" %>
    <div class="main">
        <%@ include file="/WEB-INF/views/admin/_topbar.jspf" %>
        <main class="page">
            <div class="ph">
                <div>
                    <h1 class="mono"><c:out value="${receipt.code}"/></h1>
                    <div class="meta">
                        <span class="st ${stCls}"><fmt:message key="receipt.status.${receipt.status}"/></span>
                        <span><fmt:message key="receipt.createdAt"/>&#32;<b><c:out value="${receipt.createdAtText}"/></b></span>
                        <c:if test="${not empty receipt.confirmedAt}"><span><fmt:message key="receipt.confirmedAt"/>&#32;<b><c:out value="${receipt.confirmedAtText}"/></b></span></c:if>
                    </div>
                </div>
                <div class="ph-act">
                    <a class="btn" href="${ctx}/admin/stock-receipts"><svg class="ic"><use href="#i-arrow-left"/></svg><fmt:message key="showroom.form.back"/></a>
                    <a class="btn" href="${ctx}/admin/stock-receipts/print?id=${receipt.id}" target="_blank" rel="noopener"><svg class="ic"><use href="#i-download"/></svg><fmt:message key="receipt.print"/></a>
                </div>
            </div>

            <%@ include file="/WEB-INF/views/common/flash.jspf" %>

            <div class="grid g-32">
                <div class="card">
                    <div class="card-h"><h3><fmt:message key="receipt.lines"/></h3></div>
                    <div class="tbl-wrap" style="margin-top:10px">
                        <table class="tbl">
                            <thead><tr>
                                <th>#</th><th>SKU</th><th><fmt:message key="receipt.variant"/></th>
                                <th class="right"><fmt:message key="receipt.qty"/></th>
                                <th class="right"><fmt:message key="receipt.unitCost"/></th>
                                <th class="right"><fmt:message key="receipt.lineTotal"/></th>
                            </tr></thead>
                            <tbody>
                            <c:forEach var="it" items="${receipt.items}" varStatus="st">
                                <tr>
                                    <td class="muted">${st.count}</td>
                                    <td class="mono"><c:out value="${it.variant.sku}"/></td>
                                    <td><a href="${ctx}/admin/products/edit?id=${it.variant.product.id}"><c:out value="${it.variant.product.name}"/></a><c:if test="${not empty it.variant.label}"><span class="inv-sub"><c:out value="${it.variant.label}"/></span></c:if></td>
                                    <td class="right num">${it.qty}</td>
                                    <td class="right num"><fmt:formatNumber value="${it.unitCost}" maxFractionDigits="0"/></td>
                                    <td class="right num"><fmt:formatNumber value="${it.lineTotal}" maxFractionDigits="0"/></td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                    <div class="inv-total">
                        <span><fmt:message key="receipt.totalQty"/>: <span class="num">${receipt.totalQty}</span></span>
                        <span><fmt:message key="receipt.totalCost"/>: <span class="num"><fmt:formatNumber value="${receipt.totalCost}" maxFractionDigits="0"/></span> ₫</span>
                    </div>
                </div>

                <div>
                    <div class="card">
                        <div class="card-h"><h3><fmt:message key="receipt.form.info"/></h3></div>
                        <div class="card-b">
                            <dl class="kv">
                                <dt><fmt:message key="receipt.supplier"/></dt>
                                <dd><b><a href="${ctx}/admin/suppliers/edit?id=${receipt.supplier.id}"><c:out value="${receipt.supplier.name}"/></a></b>
                                    <c:if test="${not empty receipt.supplier.phone}"><span class="inv-sub mono"><c:out value="${receipt.supplier.phone}"/></span></c:if>
                                    <c:if test="${not empty receipt.supplier.address}"><span class="inv-sub"><c:out value="${receipt.supplier.address}"/></span></c:if></dd>
                                <dt><fmt:message key="receipt.createdBy"/></dt>
                                <dd><c:out value="${receipt.createdBy.fullName}"/>&#32;<span class="muted">@<c:out value="${receipt.createdBy.username}"/></span></dd>
                                <dt><fmt:message key="receipt.note"/></dt>
                                <dd class="pre"><c:choose><c:when test="${empty receipt.note}"><span class="muted">—</span></c:when><c:otherwise><c:out value="${receipt.note}"/></c:otherwise></c:choose></dd>
                            </dl>
                        </div>
                    </div>

                    <c:if test="${receipt.draft}">
                        <div class="card" style="margin-top:16px">
                            <div class="card-h"><h3><fmt:message key="receipt.actions"/></h3></div>
                            <div class="card-b">
                                <p class="muted" style="margin-top:0"><fmt:message key="receipt.draftNote"/></p>
                                <div class="inv-actions">
                                    <c:if test="${sessionScope.currentUser.admin}">
                                        <form action="${ctx}/admin/stock-receipts/confirm" method="post">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${receipt.id}">
                                            <button type="submit" class="btn pri"
                                                    data-confirm="<fmt:message key='receipt.confirm.title'><fmt:param value='${fn:escapeXml(receipt.code)}'/></fmt:message>|<fmt:message key='receipt.confirm.msg'/>"
                                                    data-confirm-ok="<fmt:message key='receipt.confirmBtn'/>"><svg class="ic"><use href="#i-check"/></svg><fmt:message key="receipt.confirmBtn"/></button>
                                        </form>
                                    </c:if>
                                    <c:if test="${canEdit}">
                                        <a class="btn" href="${ctx}/admin/stock-receipts/edit?id=${receipt.id}"><svg class="ic"><use href="#i-pencil"/></svg><fmt:message key="product.admin.edit"/></a>
                                        <form action="${ctx}/admin/stock-receipts/cancel" method="post">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="id" value="${receipt.id}">
                                            <button type="submit" class="btn ghost"
                                                    data-confirm="<fmt:message key='receipt.cancel.title'><fmt:param value='${fn:escapeXml(receipt.code)}'/></fmt:message>|<fmt:message key='receipt.cancel.msg'/>"
                                                    data-confirm-ok="<fmt:message key='receipt.cancelBtn'/>"><svg class="ic"><use href="#i-x"/></svg><fmt:message key="receipt.cancelBtn"/></button>
                                        </form>
                                    </c:if>
                                </div>
                                <c:if test="${not sessionScope.currentUser.admin}"><p class="muted" style="margin-bottom:0"><fmt:message key="receipt.waitAdmin"/></p></c:if>
                            </div>
                        </div>
                    </c:if>
                </div>
            </div>
        </main>
    </div>
</div>
<%@ include file="/WEB-INF/views/admin/_scripts.jspf" %>
</body>
</html>
