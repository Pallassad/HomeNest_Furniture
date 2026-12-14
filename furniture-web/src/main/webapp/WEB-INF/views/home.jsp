<!DOCTYPE html>
<html lang="${lang}">
<head>
    <%@ include file="/WEB-INF/views/common/head.jspf" %>
    <link href="${ctx}/assets/css/catalog.css" rel="stylesheet">
    <title><fmt:message key="home.title"/></title>
</head>
<body>
<%@ include file="/WEB-INF/views/common/illustrations.jspf" %>
<%@ include file="/WEB-INF/views/common/site-header.jspf" %>

<c:if test="${not empty sessionScope.flash}">
    <div class="wrap page-flash"><%@ include file="/WEB-INF/views/common/flash.jspf" %></div>
</c:if>

<%-- 10/12 (@huy): ô Không gian văn phòng link tới không gian văn phòng đầu tiên có hàng.
     Banner (hero), "Cảm hứng" (F10) và "Mới về" (F2) lấy từ CSDL; chưa có dữ liệu
     thì hiện bản MẪU bên dưới.
     13/12 (@huy): khối Trợ lý chọn đồ thành form thật gửi tới /account/advisor/new (F8). --%>
<main>
  <!-- ============ HERO: banner do Admin quản lý (F10), chưa có thì dùng cảnh mẫu ============ -->
  <c:choose>
  <c:when test="${not empty banners}">
  <section class="hero hero-banners" data-slider aria-roledescription="carousel">
    <c:forEach var="b" items="${banners}" varStatus="st">
      <c:set var="bImg" value="${fn:startsWith(b.imageUrl, '/') ? ctx : ''}${b.imageUrl}"/>
      <c:set var="bLink" value="${fn:startsWith(b.linkUrl, '/') ? ctx : ''}${b.linkUrl}"/>
      <div class="slide ${st.first ? 'on' : ''}" data-slide-item>
        <img src="<c:out value='${bImg}'/>" alt="" ${st.first ? 'fetchpriority="high"' : 'loading="lazy"'}>
        <div class="hero-text">
          <h1><c:out value="${b.title}"/></h1>
          <c:if test="${not empty b.linkUrl}"><a href="<c:out value='${bLink}'/>" class="link"><fmt:message key="home.exploreCollection"/></a></c:if>
        </div>
      </div>
    </c:forEach>
    <c:if test="${fn:length(banners) > 1}">
      <div class="hero-dots">
        <c:forEach var="b" items="${banners}" varStatus="st">
          <button type="button" class="${st.first ? 'on' : ''}" data-slide-to="${st.index}" aria-label="<fmt:message key='home.slide'><fmt:param value='${st.count}'/></fmt:message>"></button>
        </c:forEach>
      </div>
    </c:if>
  </section>
  </c:when>
  <c:otherwise>
  <section class="hero">
    <svg class="scene" viewBox="0 0 1440 820" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
      <rect width="1440" height="820" fill="#5f7f6d"/>
      <rect y="600" width="1440" height="220" fill="#b8784c"/>
      <rect y="600" width="1440" height="8" fill="#b27648"/>
      <!-- cửa sổ -->
      <rect x="140" y="120" width="300" height="380" fill="#cfe1d2"/>
      <rect x="140" y="120" width="300" height="380" fill="none" stroke="#efe9dc" stroke-width="14"/>
      <line x1="290" y1="120" x2="290" y2="500" stroke="#efe9dc" stroke-width="10"/>
      <circle cx="370" cy="210" r="34" fill="#f6e3a8"/>
      <!-- tranh -->
      <rect x="760" y="170" width="200" height="250" fill="#efe9dc"/>
      <rect x="782" y="192" width="156" height="206" fill="#e9b949"/>
      <circle cx="860" cy="300" r="56" fill="#d9573b"/>
      <rect x="978" y="230" width="130" height="160" fill="#efe9dc"/>
      <rect x="994" y="246" width="98" height="128" fill="#a9c8e3"/>
      <path d="M994 374 L1040 300 L1092 374 Z" fill="#2f5a4b"/>
      <!-- thảm -->
      <ellipse cx="860" cy="720" rx="460" ry="58" fill="#efe1c6"/>
      <!-- sofa lớn -->
      <use href="#sofa" x="560" y="430" width="620" height="400" style="--c1:#e9b949;--c2:#d9a63a"/>
      <!-- đèn cây -->
      <use href="#floorlamp" x="1180" y="300" width="170" height="340" style="--c1:#f1cfc4"/>
      <!-- bàn nước + bình -->
      <use href="#table" x="760" y="640" width="220" height="150" style="--c1:#efe9dc;--c2:#d9cfbe"/>
      <use href="#vase" x="838" y="560" width="64" height="110" style="--c1:#d9573b"/>
      <!-- ghế đôn cạnh cửa sổ -->
      <use href="#stool" x="460" y="470" width="120" height="170" style="--c1:#d9573b;--c2:#bf4a30"/>
      <!-- làm tối đáy ảnh để chữ trắng dễ đọc -->
      <defs><linearGradient id="fade" x1="0" y1="0" x2="0" y2="1"><stop offset=".55" stop-color="#000" stop-opacity="0"/><stop offset="1" stop-color="#000" stop-opacity=".38"/></linearGradient></defs>
      <rect width="1440" height="820" fill="url(#fade)"/>
    </svg>
    <div class="hero-text">
      <div class="kick"><fmt:message key="home.newAutumnWinter2026"/></div>
      <h1><fmt:message key="home.pineHillCollection"/></h1>
      <a href="#" class="link js-coming-soon" data-feature="<fmt:message key='home.pineHillCollection'/>"><fmt:message key="home.exploreCollection"/></a>
    </div>
    <div class="hero-dots"><i></i><i></i><i></i></div>
  </section>
  </c:otherwise>
  </c:choose>

  <!-- ============ DANH MỤC ============ -->
  <section class="sec wrap">
    <div class="sec-head"><h2><fmt:message key="home.shopByCategory"/></h2><a href="${ctx}/products" class="u"><fmt:message key="home.allProducts"/></a></div>
    <div class="cats">
      <a class="cat" href="${ctx}/products"><div class="pic" style="background:var(--mustard)"><svg><use href="#sofa" style="--c1:#fff2cc;--c2:#f1dd9f"/></svg></div>Sofa</a>
      <a class="cat" href="${ctx}/products"><div class="pic" style="background:var(--sky)"><svg><use href="#lounge" style="--c1:#d9573b;--c2:#bf4a30"/></svg></div><fmt:message key="home.loungeChairs"/></a>
      <a class="cat" href="${ctx}/products"><div class="pic" style="background:var(--mint)"><svg><use href="#chair"/></svg></div><fmt:message key="home.diningChairs"/></a>
      <a class="cat" href="${ctx}/products"><div class="pic" style="background:var(--blush)"><svg><use href="#table"/></svg></div><fmt:message key="common.tables"/></a>
      <a class="cat" href="${ctx}/products"><div class="pic" style="background:var(--sand)"><svg><use href="#pendant"/></svg></div><fmt:message key="common.lighting"/></a>
      <a class="cat" href="${ctx}/products"><div class="pic" style="background:#dcd6ea"><svg><use href="#shelf"/></svg></div><fmt:message key="home.shelvesCabinets"/></a>
      <a class="cat" href="${ctx}/products"><div class="pic" style="background:var(--soft)"><svg><use href="#vase"/></svg></div><fmt:message key="common.accessories"/></a>
    </div>
  </section>

  <!-- ============ 2 Ô LỚN: không gian + dự án ============ -->
  <section class="sec wrap">
    <div class="feature">
      <c:set var="officeSp" value="${navSpaces['OFFICE']}"/>
      <a class="tile" href="${ctx}/products<c:if test='${not empty officeSp}'>?spaceId=${officeSp[0].id}</c:if>">
        <div class="pic ratio-45">
          <svg viewBox="0 0 800 1000" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
            <rect width="800" height="1000" fill="#a9c8e3"/><rect y="700" width="800" height="300" fill="#e8e1d3"/>
            <rect x="80" y="140" width="640" height="300" fill="#c4d9ec"/>
            <line x1="293" y1="140" x2="293" y2="440" stroke="#a9c8e3" stroke-width="8"/><line x1="506" y1="140" x2="506" y2="440" stroke="#a9c8e3" stroke-width="8"/>
            <use href="#desk" x="40" y="430" width="720" height="520" style="--c1:#d4a373;--c2:#f3f2ef"/>
            <use href="#chair" x="300" y="620" width="200" height="300" style="--c1:#222;--c2:#d9573b"/>
            <use href="#pendant" x="560" y="0" width="160" height="200" style="--c1:#e9b949;--c2:#d9a63a"/>
          </svg>
          <span class="tag"><fmt:message key="common.spaces"/></span>
        </div>
        <div class="cap"><div class="t"><fmt:message key="home.tile.officeTitle"/></div><div class="d"><fmt:message key="home.tile.officeDesc"/></div></div>
      </a>
      <a class="tile js-coming-soon" href="#" data-feature="<fmt:message key='home.featuredProject'/>">
        <div class="pic ratio-45">
          <svg viewBox="0 0 800 1000" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
            <rect width="800" height="1000" fill="#d9573b"/><rect y="680" width="800" height="320" fill="#5b3a4a"/>
            <rect x="0" y="560" width="800" height="16" fill="#efe9dc" opacity=".5"/>
            <use href="#pendant" x="120" y="0" width="200" height="240" style="--c1:#efe9dc;--c2:#d9cfbe"/>
            <use href="#pendant" x="480" y="0" width="200" height="280" style="--c1:#efe9dc;--c2:#d9cfbe"/>
            <use href="#table" x="160" y="540" width="480" height="380" style="--c1:#efe9dc;--c2:#d4c7ad"/>
            <use href="#stool" x="40" y="640" width="180" height="270" style="--c1:#e9b949;--c2:#d9a63a"/>
            <use href="#stool" x="580" y="640" width="180" height="270" style="--c1:#e9b949;--c2:#d9a63a"/>
          </svg>
          <span class="tag"><fmt:message key="home.project"/></span>
        </div>
        <div class="cap"><div class="t"><fmt:message key="home.tile.cafeTitle"/></div><div class="d"><fmt:message key="home.tile.cafeDesc"/></div></div>
      </a>
    </div>
  </section>

  <!-- ============ HÀNG MỚI VỀ ============ -->
  <section class="sec wrap">
    <div class="sec-head"><h2><fmt:message key="home.newArrivals"/></h2><a href="${ctx}/products" class="u"><fmt:message key="home.viewAll"/></a></div>
    <%-- 03/12 (Đăng): có sản phẩm thật thì hiện 4 sản phẩm mới nhất; CSDL trống thì giữ thẻ mẫu --%>
    <div class="products">
    <c:choose>
    <c:when test="${not empty newProducts}">
      <c:forEach var="p" items="${newProducts}"><%@ include file="/WEB-INF/views/product/_card.jspf" %></c:forEach>
    </c:when>
    <c:otherwise>
      <a class="product" href="${ctx}/products">
        <div class="pic"><svg><use href="#lounge" style="--c1:#d9573b;--c2:#bf4a30"/></svg>
          <span class="fav" aria-hidden="true">♡</span><span class="quick"><fmt:message key="home.addCart"/></span></div>
        <div class="name"><fmt:message key="home.shellLoungeChair"/></div>
        <div class="meta"><fmt:message key="home.bouclFabricAshWood"/></div>
        <div class="row"><span class="price">5.490.000 ₫</span>
          <span class="swatches"><i style="background:#d9573b"></i><i style="background:#e9b949"></i><i style="background:#efe9dc"></i><small>+2</small></span></div>
      </a>
      <a class="product" href="${ctx}/products">
        <div class="pic"><svg><use href="#pendant" style="--c1:#e9b949;--c2:#d9a63a"/></svg>
          <span class="fav" aria-hidden="true">♡</span><span class="quick"><fmt:message key="home.addCart"/></span></div>
        <div class="name"><fmt:message key="home.bellPendant40"/></div>
        <div class="meta"><fmt:message key="home.powderCoatedSteel"/></div>
        <div class="row"><span class="price">1.690.000 ₫</span>
          <span class="swatches"><i style="background:#e9b949"></i><i style="background:#a9c8e3"></i><i style="background:#2f5a4b"></i></span></div>
      </a>
      <a class="product" href="${ctx}/products">
        <div class="pic"><svg><use href="#chair" style="--c1:#2f5a4b;--c2:#c79a62"/></svg>
          <span class="fav" aria-hidden="true">♡</span><span class="quick"><fmt:message key="home.addCart"/></span></div>
        <div class="name"><fmt:message key="home.haGiangDiningChair"/></div>
        <div class="meta"><fmt:message key="home.ashWoodWovenRattan"/></div>
        <div class="row"><span class="price">1.850.000 ₫</span>
          <span class="swatches"><i style="background:#2f5a4b"></i><i style="background:#222"></i><i style="background:#c79a62"></i></span></div>
      </a>
      <a class="product" href="${ctx}/products">
        <div class="pic"><svg><use href="#shelf" style="--c1:#d4a373"/></svg>
          <span class="fav" aria-hidden="true">♡</span><span class="quick"><fmt:message key="home.addCart"/></span></div>
        <div class="name"><fmt:message key="home.threeTierShelf160"/></div>
        <div class="meta"><fmt:message key="home.whiteOakBlackSteel"/></div>
        <div class="row"><span class="price">3.250.000 ₫</span>
          <span class="swatches"><i style="background:#d4a373"></i><i style="background:#6b4a2e"></i></span></div>
      </a>
    </c:otherwise>
    </c:choose>
    </div>
  </section>

  <!-- ============ TRỢ LÝ CHỌN ĐỒ ============ -->
  <section class="sec">
    <div class="advisor">
      <div class="left">
        <div>
          <div class="small" style="opacity:.75;margin-bottom:14px"><fmt:message key="home.furnitureAssistant"/></div>
          <h2><fmt:message key="home.tellUsAboutRoom"/></h2>
          <p><fmt:message key="home.assistantOnlyPicksItems"/></p>
        </div>
        <div>
          <div class="chips"><button type="button" class="chip" data-group="HOME" aria-pressed="true"><fmt:message key="space.home"/></button><button type="button" class="chip" data-group="OFFICE" aria-pressed="false"><fmt:message key="space.office"/></button><button type="button" class="chip" data-group="RESTAURANT" aria-pressed="false"><fmt:message key="space.restaurant"/></button></div>
          <form class="ask" id="askForm" method="get" action="${ctx}/account/advisor/new"><input type="hidden" name="group" value="HOME"><label for="askInput" class="sr-only"><fmt:message key="home.describeRoom"/></label><input id="askInput" name="q" maxlength="500" placeholder="<fmt:message key='home.askPlaceholder'/>"><button type="submit"><fmt:message key="home.send"/></button></form>
        </div>
      </div>
      <div class="right">
        <svg viewBox="0 0 720 560" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
          <rect width="720" height="560" fill="#f1cfc4"/><rect y="420" width="720" height="140" fill="#e8b8a8"/>
          <use href="#lounge" x="80" y="200" width="260" height="280" style="--c1:#2f5a4b;--c2:#264b3e"/>
          <use href="#floorlamp" x="330" y="120" width="140" height="300" style="--c1:#efe9dc"/>
          <use href="#shelf" x="460" y="150" width="220" height="280" style="--c1:#d4a373"/>
        </svg>
        <div class="bubble" style="left:8%;top:10%"><b><fmt:message key="home.shellLoungeChair"/></b> · 5.490.000 ₫<br><span class="grey"><fmt:message key="home.highBackPerfectReading"/></span></div>
        <div class="bubble" style="right:6%;bottom:8%"><b><fmt:message key="home.bubbleTotal"/></b><br><span class="grey"><fmt:message key="home.bubbleBudget"/></span></div>
      </div>
    </div>
  </section>

  <!-- ============ CẢM HỨNG ============ -->
  <section class="sec wrap">
    <div class="sec-head"><h2><fmt:message key="common.inspiration"/></h2><a href="${ctx}/posts" class="u"><fmt:message key="home.allArticles"/></a></div>
    <c:choose>
      <c:when test="${not empty posts}">
    <div class="three">
      <c:forEach var="p" items="${posts}" varStatus="st">
        <%@ include file="/WEB-INF/views/post/_card.jspf" %>
      </c:forEach>
    </div>
      </c:when>
      <c:otherwise>
    <div class="three">
      <a class="tile js-coming-soon" href="#" data-feature="<fmt:message key='common.articles'/>">
        <div class="pic ratio-11"><svg viewBox="0 0 600 600" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
          <rect width="600" height="600" fill="#e9b949"/><rect y="430" width="600" height="170" fill="#d9a63a"/>
          <use href="#chair" x="60" y="230" width="180" height="250" style="--c1:#5b3a4a;--c2:#efe9dc"/>
          <use href="#chair" x="360" y="230" width="180" height="250" style="--c1:#5b3a4a;--c2:#efe9dc"/>
          <use href="#table" x="170" y="300" width="260" height="210" style="--c1:#efe9dc;--c2:#d9cfbe"/>
          <use href="#vase" x="265" y="190" width="70" height="120" style="--c1:#d9573b"/></svg></div>
        <div class="cap"><div class="t"><fmt:message key="home.diningTables50M"/></div><div class="d"><fmt:message key="home.5MinRead"/></div></div>
      </a>
      <a class="tile js-coming-soon" href="#" data-feature="<fmt:message key='common.articles'/>">
        <div class="pic ratio-11"><svg viewBox="0 0 600 600" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
          <rect width="600" height="600" fill="#2f5a4b"/><rect y="440" width="600" height="160" fill="#264b3e"/>
          <use href="#shelf" x="150" y="140" width="300" height="340" style="--c1:#efe9dc"/></svg></div>
        <div class="cap"><div class="t"><fmt:message key="home.arrangingBookshelfThatDoes"/></div><div class="d"><fmt:message key="home.4MinRead"/></div></div>
      </a>
      <a class="tile js-coming-soon" href="#" data-feature="<fmt:message key='common.articles'/>">
        <div class="pic ratio-11"><svg viewBox="0 0 600 600" preserveAspectRatio="xMidYMid slice" aria-hidden="true">
          <rect width="600" height="600" fill="#a9c8e3"/><rect y="450" width="600" height="150" fill="#8fb3d4"/>
          <use href="#pendant" x="200" y="0" width="200" height="250" style="--c1:#d9573b;--c2:#bf4a30"/>
          <use href="#lounge" x="170" y="270" width="260" height="270" style="--c1:#efe9dc;--c2:#d9cfbe"/></svg></div>
        <div class="cap"><div class="t"><fmt:message key="home.choosingLightsCeilingHeight"/></div><div class="d"><fmt:message key="home.3MinRead"/></div></div>
      </a>
    </div>
      </c:otherwise>
    </c:choose>

    <div class="usp">
      <div><b><fmt:message key="home.usp.delivery"/></b><span class="grey"><fmt:message key="home.usp.deliveryDesc"/></span></div>
      <div><b><fmt:message key="home.usp.warranty"/></b><span class="grey"><fmt:message key="home.usp.warrantyDesc"/></span></div>
      <div><b><fmt:message key="home.usp.returns"/></b><span class="grey"><fmt:message key="home.usp.returnsDesc"/></span></div>
      <div><b><fmt:message key="common.businessQuotes"/></b><span class="grey"><fmt:message key="home.usp.quotesDesc"/></span></div>
    </div>
  </section>
</main>

<%@ include file="/WEB-INF/views/common/site-footer.jspf" %>
<%@ include file="/WEB-INF/views/common/scripts.jspf" %>
</body>
</html>
