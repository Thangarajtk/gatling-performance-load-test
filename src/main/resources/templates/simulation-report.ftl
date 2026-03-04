<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <title>${report.title}</title>
    <style>
        :root {
            --primary:      #0f2336;
            --accent:       #2563eb;
            --accent-lt:    #eff6ff;
            --success:      #16a34a;
            --success-lt:   #f0fdf4;
            --danger:       #dc2626;
            --danger-lt:    #fef2f2;
            --warn:         #d97706;
            --warn-lt:      #fffbeb;
            --purple:       #7c3aed;
            --purple-lt:    #f5f3ff;
            --muted:        #64748b;
            --border:       #e2e8f0;
            --bg:           #f1f5f9;
            --card:         #ffffff;
            --text:         #0f172a;
            --radius:       10px;
            --shadow:       0 1px 3px rgba(0,0,0,.07);
            --shadow-md:    0 4px 12px rgba(0,0,0,.08);
        }
        *, *::before, *::after { box-sizing: border-box; margin: 0; padding: 0; }
        html { scroll-behavior: smooth; }
        body { font-family: 'Segoe UI', system-ui, -apple-system, sans-serif;
               background: var(--bg); color: var(--text); line-height: 1.6; }

        /* ── TOP NAV ─────────────────────────────── */
        .nav { position:sticky; top:0; z-index:200; background:var(--primary);
               height:56px; display:flex; align-items:center;
               padding:0 2rem; gap:2rem; box-shadow:0 2px 10px rgba(0,0,0,.35); }
        .nav-brand { color:#fff; font-weight:800; font-size:.95rem;
                     display:flex; align-items:center; gap:.55rem; white-space:nowrap; }
        .nav-dot   { width:8px; height:8px; border-radius:50%;
                     background:#60a5fa; display:inline-block; }
        .nav-links { display:flex; gap:1.4rem; flex:1; }
        .nav-links a { color:#94a3b8; text-decoration:none; font-size:.8rem;
                       font-weight:500; transition:color .15s; }
        .nav-links a:hover { color:#fff; }
        .nav-right { color:#64748b; font-size:.72rem; white-space:nowrap; }

        /* ── PAGE ────────────────────────────────── */
        .page { max-width:1380px; margin:0 auto; padding:2.5rem 2rem 5rem; }

        /* ── HERO ────────────────────────────────── */
        .hero { background:linear-gradient(135deg,var(--primary) 0%,#1e3f6a 100%);
                border-radius:var(--radius); padding:2.5rem 3rem;
                color:#fff; margin-bottom:2rem; position:relative; overflow:hidden; }
        .hero::before { content:''; position:absolute; right:-80px; top:-80px;
            width:300px; height:300px; border-radius:50%; background:rgba(255,255,255,.03); }
        .hero-row  { display:flex; align-items:flex-start;
                     justify-content:space-between; gap:2rem; }
        .hero h1   { font-size:1.9rem; font-weight:900; margin-bottom:.3rem; }
        .hero p    { color:#93c5fd; font-size:.9rem; }
        .meta-grid { display:grid; grid-template-columns:1fr 1fr;
                     gap:.35rem 2rem; margin-top:1.4rem; }
        .meta-item { display:flex; flex-direction:column; }
        .meta-lbl  { font-size:.62rem; text-transform:uppercase;
                     letter-spacing:.1em; color:#60a5fa; }
        .meta-val  { font-size:.83rem; color:#e0f2fe; font-weight:600; }
        .hero-badge { flex-shrink:0; display:flex; flex-direction:column;
                      align-items:center; gap:.45rem; }
        .status-badge { padding:.7rem 1.4rem; border-radius:var(--radius);
                        font-size:1.05rem; font-weight:900; letter-spacing:.08em; }
        .badge-pass { background:rgba(22,163,74,.25); color:#86efac;
                      border:2px solid rgba(22,163,74,.4); }
        .badge-fail { background:rgba(220,38,38,.25); color:#fca5a5;
                      border:2px solid rgba(220,38,38,.4); }
        .badge-sub  { font-size:.68rem; color:#94a3b8; }

        /* ── SECTION HEADING ─────────────────────── */
        .sec-title { font-size:.75rem; font-weight:800; text-transform:uppercase;
                     letter-spacing:.1em; color:var(--primary);
                     border-left:4px solid var(--accent); padding-left:.7rem;
                     margin:2.25rem 0 1rem; }

        /* ── KPI GRID ────────────────────────────── */
        .kpi-grid { display:grid; grid-template-columns:repeat(auto-fit,minmax(155px,1fr));
                    gap:1rem; margin-bottom:1.5rem; }
        .kpi { background:var(--card); border-radius:var(--radius);
               padding:1.2rem 1.4rem; box-shadow:var(--shadow);
               border-top:4px solid transparent; transition:transform .15s; }
        .kpi:hover { transform:translateY(-2px); }
        .kpi.blue   { border-top-color:var(--accent);  }
        .kpi.green  { border-top-color:var(--success); }
        .kpi.red    { border-top-color:var(--danger);  }
        .kpi.orange { border-top-color:var(--warn);    }
        .kpi.purple { border-top-color:var(--purple);  }
        .kpi-lbl { font-size:.64rem; text-transform:uppercase;
                   letter-spacing:.08em; color:var(--muted); margin-bottom:.35rem; }
        .kpi-val { font-size:2rem; font-weight:900; line-height:1; }
        .kpi.blue   .kpi-val { color:var(--accent);  }
        .kpi.green  .kpi-val { color:var(--success); }
        .kpi.red    .kpi-val { color:var(--danger);  }
        .kpi.orange .kpi-val { color:var(--warn);    }
        .kpi.purple .kpi-val { color:var(--purple);  }
        .kpi-sub { font-size:.7rem; color:var(--muted); margin-top:.25rem; }

        /* ── RUN SUMMARY CARDS ───────────────────── */
        .run-cards { display:grid; grid-template-columns:repeat(auto-fit,minmax(330px,1fr));
                     gap:1rem; margin-bottom:1.5rem; }
        .run-card  { background:var(--card); border-radius:var(--radius);
                     box-shadow:var(--shadow-md); overflow:hidden;
                     border:1px solid var(--border); }
        .rc-head { padding:.9rem 1.2rem; display:flex;
                   align-items:center; justify-content:space-between; }
        .rc-head.pass-bg { background:linear-gradient(90deg,#f0fdf4,#fff); }
        .rc-head.fail-bg { background:linear-gradient(90deg,#fef2f2,#fff); }
        .rc-title { font-weight:700; font-size:.88rem; color:var(--text); }
        .rc-id    { font-family:'Courier New',monospace; font-size:.67rem;
                    color:var(--muted); margin-top:.12rem; }
        .rc-stats { display:grid; grid-template-columns:repeat(4,1fr);
                    padding:.9rem 1.2rem; gap:.4rem; }
        .rc-stat  { display:flex; flex-direction:column; align-items:center; gap:.12rem; }
        .rc-sv    { font-size:1.25rem; font-weight:800; line-height:1; }
        .rc-sl    { font-size:.6rem; text-transform:uppercase;
                    letter-spacing:.07em; color:var(--muted); }
        .rc-stat.tot .rc-sv { color:var(--accent);  }
        .rc-stat.pas .rc-sv { color:var(--success); }
        .rc-stat.fal .rc-sv { color:var(--danger);  }
        .rc-stat.rte .rc-sv { color:var(--purple);  }
        .rc-foot { padding:.65rem 1.2rem; border-top:1px solid var(--border);
                   font-size:.7rem; color:var(--muted);
                   display:flex; justify-content:space-between; }

        /* ── PILL ────────────────────────────────── */
        .pill { display:inline-flex; align-items:center; gap:.28rem;
                padding:.18rem .6rem; border-radius:99px;
                font-size:.66rem; font-weight:700; letter-spacing:.04em; }
        .pill::before { content:'●'; font-size:.48rem; }
        .pill.ok   { background:var(--success-lt); color:var(--success); }
        .pill.fail { background:var(--danger-lt);  color:var(--danger);  }
        .pill.warn { background:var(--warn-lt);    color:var(--warn);    }
        .pill.info { background:var(--accent-lt);  color:var(--accent);  }

        /* ── TABLE ───────────────────────────────── */
        .tbl-wrap { background:var(--card); border-radius:var(--radius);
                    box-shadow:var(--shadow-md); overflow:hidden;
                    margin-bottom:1.5rem; border:1px solid var(--border); }
        table  { width:100%; border-collapse:collapse; font-size:.82rem; }
        thead  { background:var(--primary); color:#fff; }
        thead th { padding:.85rem 1rem; text-align:left; font-size:.63rem;
                   text-transform:uppercase; letter-spacing:.08em;
                   font-weight:700; white-space:nowrap; }
        .th-r  { text-align:right !important; }
        tbody tr { border-bottom:1px solid var(--border); transition:background .12s; }
        tbody tr:last-child { border-bottom:none; }
        tbody tr:hover { background:#f8fafc; }
        tbody td { padding:.75rem 1rem; vertical-align:middle; }
        .td-r    { text-align:right; font-variant-numeric:tabular-nums; }

        /* ── PROGRESS ────────────────────────────── */
        .prog   { background:#e2e8f0; border-radius:99px; height:5px;
                  overflow:hidden; margin-top:.3rem; }
        .prog-b { height:100%; border-radius:99px; }
        .prog-b.ok   { background:var(--success); }
        .prog-b.fail { background:var(--danger);  }
        .prog-b.warn { background:var(--warn);    }

        /* ── SIM BLOCK ───────────────────────────── */
        .sim-block { background:var(--card); border-radius:var(--radius);
                     box-shadow:var(--shadow-md); border:1px solid var(--border);
                     margin-bottom:2.5rem; overflow:hidden; }
        .sb-head { padding:1rem 1.4rem; display:flex;
                   align-items:center; justify-content:space-between;
                   border-bottom:1px solid var(--border); }
        .sb-head.pass-bg { background:linear-gradient(90deg,#f0fdf4 0%,#fff 70%); }
        .sb-head.fail-bg { background:linear-gradient(90deg,#fef2f2 0%,#fff 70%); }
        .sb-title { font-weight:800; font-size:.98rem; color:var(--text); }
        .sb-meta  { font-size:.71rem; color:var(--muted); margin-top:.18rem; }

        /* ── INFO GRID ───────────────────────────── */
        .info-grid { display:grid; grid-template-columns:repeat(auto-fit,minmax(190px,1fr));
                     gap:.65rem 2rem; padding:1.1rem 1.4rem;
                     border-bottom:1px solid var(--border); background:#fafafa; }
        .ii     { display:flex; flex-direction:column; gap:.1rem; }
        .ii-lbl { font-size:.62rem; text-transform:uppercase;
                  letter-spacing:.08em; color:var(--muted); }
        .ii-val { font-size:.83rem; font-weight:600; color:var(--text); word-break:break-all; }

        /* ── ERROR BANNER ────────────────────────── */
        .err-banner { background:var(--danger-lt); border-left:4px solid var(--danger);
                      padding:.9rem 1.2rem; margin:.75rem 1.4rem; border-radius:6px; }
        .err-title  { font-weight:700; color:var(--danger); font-size:.8rem;
                      margin-bottom:.45rem; }
        .err-banner ul { list-style:none; display:flex; flex-direction:column; gap:.3rem; }
        .err-banner li { font-size:.76rem; color:#7f1d1d;
                         font-family:'Courier New',monospace;
                         background:rgba(220,38,38,.07); border-radius:4px;
                         padding:.28rem .55rem; }

        /* ── SUB-SECTION LABEL ───────────────────── */
        .sub-lbl { font-size:.7rem; font-weight:700; text-transform:uppercase;
                   letter-spacing:.09em; color:var(--primary);
                   padding:.75rem 1.4rem .4rem;
                   border-top:1px solid var(--border); background:#fafafa; }

        /* ── GLOBAL METRICS STRIP ────────────────── */
        .metrics-hero { display:grid;
                        grid-template-columns:repeat(auto-fit,minmax(115px,1fr));
                        gap:.7rem; padding:1rem 1.4rem;
                        border-bottom:1px solid var(--border); }
        .mh-card { background:var(--bg); border-radius:8px;
                   padding:.75rem .9rem; text-align:center;
                   border:1px solid var(--border); }
        .mh-lbl  { font-size:.59rem; text-transform:uppercase;
                   letter-spacing:.08em; color:var(--muted); margin-bottom:.22rem; }
        .mh-val  { font-size:1.3rem; font-weight:800; line-height:1; }
        .mh-unit { font-size:.63rem; color:var(--muted); margin-top:.12rem; }
        .mh-card.c-blue   .mh-val { color:var(--accent);  }
        .mh-card.c-green  .mh-val { color:var(--success); }
        .mh-card.c-orange .mh-val { color:var(--warn);    }
        .mh-card.c-red    .mh-val { color:var(--danger);  }
        .mh-card.c-purple .mh-val { color:var(--purple);  }

        /* ── RT DISTRIBUTION BAR ─────────────────── */
        .rt-bar   { display:flex; height:12px; border-radius:99px; overflow:hidden; }
        .rt-seg   { height:100%; }
        .rt-fast  { background:#16a34a; }
        .rt-slow  { background:#d97706; }
        .rt-vslow { background:#ef4444; }
        .rt-fail  { background:#991b1b; }
        .rt-legend { display:flex; gap:.65rem; flex-wrap:wrap;
                     margin-top:.3rem; font-size:.63rem; color:var(--muted); }
        .rt-dot   { width:7px; height:7px; border-radius:50%;
                    display:inline-block; margin-right:.18rem; }

        /* ── FOOTER ──────────────────────────────── */
        .page-footer { margin-top:3rem; padding-top:1.4rem;
                       border-top:1px solid var(--border);
                       display:flex; justify-content:space-between;
                       align-items:center; font-size:.7rem; color:var(--muted); }
    </style>
</head>
<body>

<!-- ═══ NAV ═══ -->
<nav class="nav">
    <div class="nav-brand"><span class="nav-dot"></span>Performance Engineering</div>
    <div class="nav-links">
        <a href="#summary">Summary</a>
        <a href="#simulations">Simulations</a>
        <a href="#allrequests">All Requests</a>
    </div>
    <div class="nav-right">Generated: ${report.generatedAt} &nbsp;|&nbsp; v${report.reportVersion}</div>
</nav>

<main class="page">

    <!-- ═══ HERO ═══ -->
    <div class="hero">
        <div class="hero-row">
            <div>
                <h1>${report.title}</h1>
                <p>${report.subtitle}</p>
                <div class="meta-grid">
                    <div class="meta-item"><span class="meta-lbl">Run Date</span>
                        <span class="meta-val">${report.runDate}</span></div>
                    <div class="meta-item"><span class="meta-lbl">Environment</span>
                        <span class="meta-val">${report.environment}</span></div>
                    <div class="meta-item"><span class="meta-lbl">Gatling Directory</span>
                        <span class="meta-val">${report.gatlingDir}</span></div>
                    <div class="meta-item"><span class="meta-lbl">Base URL</span>
                        <span class="meta-val">${report.baseUrl}</span></div>
                    <div class="meta-item"><span class="meta-lbl">Simulations Executed</span>
                        <span class="meta-val">${consolidated.totalSimulations}</span></div>
                    <div class="meta-item"><span class="meta-lbl">Output</span>
                        <span class="meta-val">target/gatling/consolidated-report.html</span></div>
                </div>
            </div>
            <div class="hero-badge">
                <#if consolidated.overallStatus == "PASSED">
                <div class="status-badge badge-pass">&#10003; PASSED</div>
                <#else>
                <div class="status-badge badge-fail">&#10007; FAILED</div>
                </#if>
                <div class="badge-sub">Overall Result</div>
            </div>
        </div>
    </div>

    <!-- ═══ KPIs ═══ -->
    <div id="summary" class="sec-title">Consolidated Summary</div>
    <div class="kpi-grid">
        <div class="kpi blue">
            <div class="kpi-lbl">Total Requests</div>
            <div class="kpi-val">${consolidated.totalRequests}</div>
            <div class="kpi-sub">across ${consolidated.totalSimulations} simulation(s)</div>
        </div>
        <div class="kpi green">
            <div class="kpi-lbl">Passed</div>
            <div class="kpi-val">${consolidated.passedRequests}</div>
            <div class="kpi-sub">${consolidated.passRate}% success rate</div>
        </div>
        <div class="kpi red">
            <div class="kpi-lbl">Failed</div>
            <div class="kpi-val">${consolidated.failedRequests}</div>
            <div class="kpi-sub">${consolidated.failRate}% failure rate</div>
        </div>
        <div class="kpi orange">
            <div class="kpi-lbl">Simulations</div>
            <div class="kpi-val">${consolidated.totalSimulations}</div>
            <div class="kpi-sub">${consolidated.passedSimulations} passed / ${consolidated.failedSimulations} failed</div>
        </div>
        <div class="kpi purple">
            <div class="kpi-lbl">Assertion Failures</div>
            <div class="kpi-val">${consolidated.totalErrors}</div>
            <div class="kpi-sub">total across all runs</div>
        </div>
    </div>

    <!-- ═══ RUN OVERVIEW CARDS ═══ -->
    <div class="run-cards">
        <#list simulations as sim>
        <div class="run-card">
            <div class="rc-head <#if sim.summary.overallStatus == "PASSED">pass-bg<#else>fail-bg</#if>">
                <div>
                    <div class="rc-title">${sim.info.simulationName}</div>
                    <div class="rc-id">${sim.info.runFolderName}</div>
                </div>
                <#if sim.summary.overallStatus == "PASSED">
                <span class="pill ok">PASS</span>
                <#else>
                <span class="pill fail">FAIL</span>
                </#if>
            </div>
            <div class="rc-stats">
                <div class="rc-stat tot"><span class="rc-sv">${sim.summary.totalRequests}</span><span class="rc-sl">Total</span></div>
                <div class="rc-stat pas"><span class="rc-sv">${sim.summary.passedRequests}</span><span class="rc-sl">Passed</span></div>
                <div class="rc-stat fal"><span class="rc-sv">${sim.summary.failedRequests}</span><span class="rc-sl">Failed</span></div>
                <div class="rc-stat rte"><span class="rc-sv">${sim.summary.passRate}%</span><span class="rc-sl">Pass Rate</span></div>
            </div>
            <div class="rc-foot">
                <span>&#128337; ${sim.info.startTime}</span>
                <span>${sim.info.testSuite}</span>
            </div>
        </div>
        </#list>
    </div>

    <!-- ═══ PER-SIMULATION DETAIL ═══ -->
    <div id="simulations" class="sec-title">Per-Simulation Detail</div>
    <#list simulations as sim>
    <div class="sim-block" id="sim-${sim?index + 1}">

        <!-- block header -->
        <div class="sb-head <#if sim.summary.overallStatus == "PASSED">pass-bg<#else>fail-bg</#if>">
            <div>
                <div class="sb-title">&#9654;&nbsp;${sim?index + 1}.&nbsp; ${sim.info.simulationName}</div>
                <div class="sb-meta">
                    ${sim.info.className} &nbsp;|&nbsp; ${sim.info.startTime}
                    &nbsp;|&nbsp; ${sim.info.runFolderName}
                </div>
            </div>
            <#if sim.summary.overallStatus == "PASSED">
            <span class="pill ok">ALL PASS</span>
            <#else>
            <span class="pill fail">${sim.summary.failedRequests} FAILED</span>
            </#if>
        </div>

        <!-- simulation metadata -->
        <div class="info-grid">
            <div class="ii"><span class="ii-lbl">Simulation Class</span>
                <span class="ii-val">${sim.info.className}</span></div>
            <div class="ii"><span class="ii-lbl">Run Folder</span>
                <span class="ii-val" style="font-family:'Courier New',monospace;font-size:.76rem;">${sim.info.runFolderName}</span></div>
            <div class="ii"><span class="ii-lbl">Framework</span>
                <span class="ii-val">${sim.info.frameworkVersion}</span></div>
            <div class="ii"><span class="ii-lbl">Start Time</span>
                <span class="ii-val">${sim.info.startTime}</span></div>
            <div class="ii"><span class="ii-lbl">Mean Req/sec (global)</span>
                <span class="ii-val">${sim.globalMetrics.meanReqPerSec}</span></div>
            <div class="ii"><span class="ii-lbl">Stats Source</span>
                <span class="ii-val" style="font-family:'Courier New',monospace;font-size:.76rem;">${sim.info.statsPath}</span></div>
        </div>

        <!-- global response-time metrics strip -->
        <div class="sub-lbl">&#9680;&nbsp; Global Response-Time Metrics (All Requests Combined)</div>
        <div class="metrics-hero">
            <div class="mh-card c-blue">
                <div class="mh-lbl">Min</div>
                <div class="mh-val">${sim.globalMetrics.minResponseTime}</div>
                <div class="mh-unit">ms</div>
            </div>
            <div class="mh-card c-green">
                <div class="mh-lbl">p50 (Median)</div>
                <div class="mh-val">${sim.globalMetrics.p50}</div>
                <div class="mh-unit">ms</div>
            </div>
            <div class="mh-card c-green">
                <div class="mh-lbl">p75</div>
                <div class="mh-val">${sim.globalMetrics.p75}</div>
                <div class="mh-unit">ms</div>
            </div>
            <div class="mh-card c-orange">
                <div class="mh-lbl">p95</div>
                <div class="mh-val">${sim.globalMetrics.p95}</div>
                <div class="mh-unit">ms</div>
            </div>
            <div class="mh-card c-red">
                <div class="mh-lbl">p99</div>
                <div class="mh-val">${sim.globalMetrics.p99}</div>
                <div class="mh-unit">ms</div>
            </div>
            <div class="mh-card c-red">
                <div class="mh-lbl">Max</div>
                <div class="mh-val">${sim.globalMetrics.maxResponseTime}</div>
                <div class="mh-unit">ms</div>
            </div>
            <div class="mh-card c-purple">
                <div class="mh-lbl">Mean</div>
                <div class="mh-val">${sim.globalMetrics.meanResponseTime}</div>
                <div class="mh-unit">ms</div>
            </div>
            <div class="mh-card c-orange">
                <div class="mh-lbl">Std Dev</div>
                <div class="mh-val">${sim.globalMetrics.stdDev}</div>
                <div class="mh-unit">ms</div>
            </div>
        </div>

        <!-- response-time distribution bar -->
        <div style="padding:.75rem 1.4rem; border-bottom:1px solid var(--border);">
            <div style="font-size:.65rem;color:var(--muted);margin-bottom:.4rem;font-weight:700;text-transform:uppercase;letter-spacing:.08em;">
                Response-Time Distribution</div>
            <div class="rt-bar">
                <div class="rt-seg rt-fast"  style="width:${sim.globalMetrics.pctFast}%"  title="t &lt; 800ms"></div>
                <div class="rt-seg rt-slow"  style="width:${sim.globalMetrics.pctSlow}%"  title="800–1200ms"></div>
                <div class="rt-seg rt-vslow" style="width:${sim.globalMetrics.pctVSlow}%" title="t &ge; 1200ms"></div>
                <div class="rt-seg rt-fail"  style="width:${sim.globalMetrics.pctFailed}%" title="Failed"></div>
            </div>
            <div class="rt-legend">
                <span><span class="rt-dot" style="background:#16a34a;"></span>t &lt; 800ms &mdash; ${sim.globalMetrics.pctFast}%</span>
                <span><span class="rt-dot" style="background:#d97706;"></span>800&ndash;1200ms &mdash; ${sim.globalMetrics.pctSlow}%</span>
                <span><span class="rt-dot" style="background:#ef4444;"></span>t &ge; 1200ms &mdash; ${sim.globalMetrics.pctVSlow}%</span>
                <span><span class="rt-dot" style="background:#991b1b;"></span>Failed &mdash; ${sim.globalMetrics.pctFailed}%</span>
            </div>
        </div>

        <!-- assertion failures -->
        <#if sim.errors?has_content>
        <div class="err-banner">
            <div class="err-title">&#9888;&nbsp; ${sim.errors?size} assertion failure(s) detected</div>
            <ul>
                <#list sim.errors as err>
                <li>&#10007; [${err.requestName}] &nbsp;${err.message}</li>
                </#list>
            </ul>
        </div>
        </#if>

        <!-- per-request detailed metrics table -->
        <div class="sub-lbl">&#9776;&nbsp; Per-Request Detailed Metrics</div>
        <div style="overflow-x:auto;">
        <table>
            <thead>
                <tr>
                    <th>#</th>
                    <th>Request Name</th>
                    <th>Method</th>
                    <th>Status</th>
                    <th class="th-r">Total</th>
                    <th class="th-r">OK</th>
                    <th class="th-r">KO</th>
                    <th class="th-r">Min (ms)</th>
                    <th class="th-r">p50 (ms)</th>
                    <th class="th-r">p75 (ms)</th>
                    <th class="th-r">p95 (ms)</th>
                    <th class="th-r">p99 (ms)</th>
                    <th class="th-r">Max (ms)</th>
                    <th class="th-r">Mean (ms)</th>
                    <th class="th-r">Std Dev</th>
                    <th class="th-r">Req/s</th>
                    <th>Pass Rate</th>
                    <th>Distribution</th>
                </tr>
            </thead>
            <tbody>
                <#list sim.requests as req>
                <tr>
                    <td style="color:var(--muted);font-size:.7rem;">${req?index + 1}</td>
                    <td style="min-width:170px;"><strong>${req.name}</strong></td>
                    <td><span class="pill info">${req.method}</span></td>
                    <td>
                        <#if req.status == "PASS"><span class="pill ok">PASS</span>
                        <#elseif req.status == "FAIL"><span class="pill fail">FAIL</span>
                        <#else><span class="pill warn">${req.status}</span></#if>
                    </td>
                    <td class="td-r">${req.totalCount}</td>
                    <td class="td-r" style="color:var(--success);font-weight:700;">${req.okCount}</td>
                    <td class="td-r" style="color:var(--danger);font-weight:700;">${req.koCount}</td>
                    <td class="td-r">${req.minResponseTime}</td>
                    <td class="td-r" style="font-weight:700;">${req.p50}</td>
                    <td class="td-r">${req.p75}</td>
                    <td class="td-r" style="color:var(--warn);font-weight:600;">${req.p95}</td>
                    <td class="td-r" style="color:var(--danger);font-weight:600;">${req.p99}</td>
                    <td class="td-r" style="color:var(--danger);font-weight:700;">${req.maxResponseTime}</td>
                    <td class="td-r">${req.meanResponseTime}</td>
                    <td class="td-r" style="color:var(--muted);">${req.stdDev}</td>
                    <td class="td-r">${req.meanReqPerSec}</td>
                    <td style="min-width:110px;">
                        <div style="font-size:.73rem;">${req.passRate}%</div>
                        <div class="prog">
                            <div class="prog-b <#if (req.passRate?number >= 90)>ok<#elseif (req.passRate?number >= 60)>warn<#else>fail</#if>"
                                 style="width:${req.passRate}%"></div>
                        </div>
                    </td>
                    <td style="min-width:110px;">
                        <div class="rt-bar" style="height:9px;">
                            <div class="rt-seg rt-fast"  style="width:${req.pctFast}%"  title="t &lt; 800ms"></div>
                            <div class="rt-seg rt-slow"  style="width:${req.pctSlow}%"  title="800&ndash;1200ms"></div>
                            <div class="rt-seg rt-vslow" style="width:${req.pctVSlow}%" title="t &ge; 1200ms"></div>
                            <div class="rt-seg rt-fail"  style="width:${req.pctFailed}%" title="Failed"></div>
                        </div>
                        <div style="font-size:.6rem;color:var(--muted);margin-top:.2rem;">
                            ${req.pctFast}% / ${req.pctSlow}% / ${req.pctVSlow}% / ${req.pctFailed}%</div>
                    </td>
                </tr>
                </#list>
            </tbody>
        </table>
        </div>
    </div>
    </#list>

    <!-- ═══ CONSOLIDATED ALL-REQUESTS TABLE ═══ -->
    <div id="allrequests" class="sec-title">All Requests — Consolidated Metrics</div>
    <div class="tbl-wrap" style="overflow-x:auto;">
        <table>
            <thead>
                <tr>
                    <th>#</th>
                    <th>Simulation</th>
                    <th>Request Name</th>
                    <th>Method</th>
                    <th>Status</th>
                    <th class="th-r">Total</th>
                    <th class="th-r">OK</th>
                    <th class="th-r">KO</th>
                    <th class="th-r">Min (ms)</th>
                    <th class="th-r">p50 (ms)</th>
                    <th class="th-r">p75 (ms)</th>
                    <th class="th-r">p95 (ms)</th>
                    <th class="th-r">p99 (ms)</th>
                    <th class="th-r">Max (ms)</th>
                    <th class="th-r">Mean (ms)</th>
                    <th class="th-r">Std Dev</th>
                    <th class="th-r">Req/s</th>
                    <th>Pass Rate</th>
                </tr>
            </thead>
            <tbody>
                <#list allRequests as req>
                <tr>
                    <td style="color:var(--muted);font-size:.7rem;">${req?index + 1}</td>
                    <td style="font-size:.73rem;max-width:150px;">${req.simulationName}</td>
                    <td><strong>${req.name}</strong></td>
                    <td><span class="pill info">${req.method}</span></td>
                    <td>
                        <#if req.status == "PASS"><span class="pill ok">PASS</span>
                        <#else><span class="pill fail">FAIL</span></#if>
                    </td>
                    <td class="td-r">${req.totalCount}</td>
                    <td class="td-r" style="color:var(--success);font-weight:700;">${req.okCount}</td>
                    <td class="td-r" style="color:var(--danger);font-weight:700;">${req.koCount}</td>
                    <td class="td-r">${req.minResponseTime}</td>
                    <td class="td-r" style="font-weight:700;">${req.p50}</td>
                    <td class="td-r">${req.p75}</td>
                    <td class="td-r" style="color:var(--warn);font-weight:600;">${req.p95}</td>
                    <td class="td-r" style="color:var(--danger);font-weight:600;">${req.p99}</td>
                    <td class="td-r" style="color:var(--danger);font-weight:700;">${req.maxResponseTime}</td>
                    <td class="td-r">${req.meanResponseTime}</td>
                    <td class="td-r" style="color:var(--muted);">${req.stdDev}</td>
                    <td class="td-r">${req.meanReqPerSec}</td>
                    <td style="min-width:100px;">
                        <div style="font-size:.73rem;">${req.passRate}%</div>
                        <div class="prog">
                            <div class="prog-b <#if (req.passRate?number >= 90)>ok<#elseif (req.passRate?number >= 60)>warn<#else>fail</#if>"
                                 style="width:${req.passRate}%"></div>
                        </div>
                    </td>
                </tr>
                </#list>
            </tbody>
        </table>
    </div>

    <div class="page-footer">
        <div>Performance Engineering &nbsp;|&nbsp; Apache FreeMarker</div>
        <div>${report.generatedAt} &nbsp;|&nbsp; Report v${report.reportVersion}</div>
    </div>

</main>
</body>
</html>
