<%-- Bản in phiếu nhập kho (F4 – Nguyễn Văn Đăng). Trang riêng khổ A4, không có menu quản trị.
     Mở ở tab mới rồi bấm In (hoặc Ctrl+P); chọn "Lưu thành PDF" để xuất file. Phiếu chưa duyệt có chữ chìm BẢN NHÁP / ĐÃ HỦY. --%>
<!DOCTYPE html>
<html lang="${lang}">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <meta name="robots" content="noindex">
    <link href="${ctx}/assets/css/fonts.css" rel="stylesheet">
    <title><fmt:message key="receipt.printTitle"/> <c:out value="${receipt.code}"/></title>
    <style>
        @page{size:A4;margin:14mm 12mm}
        *{box-sizing:border-box}
        body{margin:0;background:#eef0f3;color:#111;font:13px/1.45 "Be Vietnam Pro","IBM Plex Sans",Arial,sans-serif}
        .sheet{position:relative;width:210mm;min-height:297mm;margin:16px auto;padding:14mm 12mm;background:#fff;box-shadow:0 2px 12px rgba(0,0,0,.12);overflow:hidden}
        .bar{max-width:210mm;margin:16px auto 0;display:flex;justify-content:flex-end;gap:8px}
        .bar button,.bar a{font:inherit;padding:7px 14px;border:1px solid #c9cdd5;border-radius:6px;background:#fff;color:#111;text-decoration:none;cursor:pointer}
        .bar button{background:#111;color:#fff;border-color:#111}
        .head{display:flex;justify-content:space-between;align-items:flex-start;border-bottom:2px solid #111;padding-bottom:10px}
        .brand b{display:block;font-size:20px;letter-spacing:.5px}
        .brand span{color:#555;font-size:12px}
        .no{text-align:right;font-size:12px}
        .no b{font-family:"IBM Plex Mono",monospace;font-size:14px}
        h1{text-align:center;font-size:20px;margin:18px 0 2px;letter-spacing:1px}
        .date{text-align:center;font-style:italic;color:#444;margin-bottom:14px}
        .info{display:grid;grid-template-columns:150px 1fr;gap:4px 10px;margin-bottom:14px}
        .info dt{color:#444}.info dd{margin:0;font-weight:500}
        table{width:100%;border-collapse:collapse}
        th,td{border:1px solid #333;padding:6px 7px;vertical-align:top}
        th{background:#f1f2f4;font-weight:600;font-size:12px}
        .r{text-align:right;font-variant-numeric:tabular-nums}
        .c{text-align:center}
        .mono{font-family:"IBM Plex Mono",monospace;font-size:12px}
        .sub{display:block;color:#555;font-size:11.5px}
        tfoot td{font-weight:600}
        .sign{display:grid;grid-template-columns:repeat(4,1fr);gap:8px;margin-top:22px;text-align:center}
        .sign b{display:block}.sign i{color:#555;font-size:11.5px}
        .sign div{min-height:110px}
        .wm{position:absolute;top:42%;left:50%;transform:translate(-50%,-50%) rotate(-28deg);font-size:84px;font-weight:700;color:rgba(200,0,0,.09);white-space:nowrap;pointer-events:none}
        @media print{body{background:#fff}.bar{display:none}.sheet{margin:0;width:auto;min-height:0;padding:0;box-shadow:none}}
    </style>
</head>
<body>
<div class="bar">
    <a href="${ctx}/admin/stock-receipts/view?id=${receipt.id}"><fmt:message key="showroom.form.back"/></a>
    <button type="button" onclick="window.print()"><fmt:message key="receipt.print"/></button>
</div>
<div class="sheet">
    <c:if test="${not (receipt.status == 'CONFIRMED')}"><div class="wm"><fmt:message key="receipt.watermark.${receipt.status}"/></div></c:if>

    <div class="head">
        <div class="brand"><b>HOMENEST</b><span><fmt:message key="receipt.print.company"/></span></div>
        <div class="no">
            <div><fmt:message key="receipt.code"/>: <b><c:out value="${receipt.code}"/></b></div>
            <div><fmt:message key="common.status"/>: <fmt:message key="receipt.status.${receipt.status}"/></div>
        </div>
    </div>

    <h1><fmt:message key="receipt.printTitle"/></h1>
    <div class="date">
        <c:choose>
            <c:when test="${not empty receipt.confirmedAt}"><fmt:message key="receipt.confirmedAt"/>: <c:out value="${receipt.confirmedAtText}"/></c:when>
            <c:otherwise><fmt:message key="receipt.createdAt"/>: <c:out value="${receipt.createdAtText}"/></c:otherwise>
        </c:choose>
    </div>

    <dl class="info">
        <dt><fmt:message key="receipt.supplier"/>:</dt><dd><c:out value="${receipt.supplier.name}"/></dd>
        <c:if test="${not empty receipt.supplier.address}"><dt><fmt:message key="supplier.address"/>:</dt><dd><c:out value="${receipt.supplier.address}"/></dd></c:if>
        <c:if test="${not empty receipt.supplier.contactName or not empty receipt.supplier.phone}"><dt><fmt:message key="supplier.contact"/>:</dt><dd><c:out value="${receipt.supplier.contactName}"/>&#32;<c:out value="${receipt.supplier.phone}"/></dd></c:if>
        <dt><fmt:message key="receipt.createdBy"/>:</dt><dd><c:out value="${receipt.createdBy.fullName}"/></dd>
        <c:if test="${not empty receipt.note}"><dt><fmt:message key="receipt.note"/>:</dt><dd><c:out value="${receipt.note}"/></dd></c:if>
    </dl>

    <table>
        <thead><tr>
            <th class="c" style="width:34px"><fmt:message key="receipt.print.no"/></th>
            <th style="width:120px">SKU</th>
            <th><fmt:message key="receipt.variant"/></th>
            <th class="r" style="width:70px"><fmt:message key="receipt.qty"/></th>
            <th class="r" style="width:110px"><fmt:message key="receipt.unitCost"/></th>
            <th class="r" style="width:120px"><fmt:message key="receipt.lineTotal"/></th>
        </tr></thead>
        <tbody>
        <c:forEach var="it" items="${receipt.items}" varStatus="st">
            <tr>
                <td class="c">${st.count}</td>
                <td class="mono"><c:out value="${it.variant.sku}"/></td>
                <td><c:out value="${it.variant.product.name}"/><c:if test="${not empty it.variant.label}"><span class="sub"><c:out value="${it.variant.label}"/></span></c:if></td>
                <td class="r">${it.qty}</td>
                <td class="r"><fmt:formatNumber value="${it.unitCost}" maxFractionDigits="0"/></td>
                <td class="r"><fmt:formatNumber value="${it.lineTotal}" maxFractionDigits="0"/></td>
            </tr>
        </c:forEach>
        </tbody>
        <tfoot><tr>
            <td colspan="3" class="r"><fmt:message key="receipt.print.total"/></td>
            <td class="r">${receipt.totalQty}</td>
            <td></td>
            <td class="r"><fmt:formatNumber value="${receipt.totalCost}" maxFractionDigits="0"/> ₫</td>
        </tr></tfoot>
    </table>

    <div class="sign">
        <div><b><fmt:message key="receipt.print.signCreator"/></b><i><fmt:message key="receipt.print.signHint"/></i></div>
        <div><b><fmt:message key="receipt.print.signDeliverer"/></b><i><fmt:message key="receipt.print.signHint"/></i></div>
        <div><b><fmt:message key="receipt.print.signKeeper"/></b><i><fmt:message key="receipt.print.signHint"/></i></div>
        <div><b><fmt:message key="receipt.print.signApprover"/></b><i><fmt:message key="receipt.print.signHint"/></i></div>
    </div>
</div>
</body>
</html>
