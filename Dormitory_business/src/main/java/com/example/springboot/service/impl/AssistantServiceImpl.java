package com.example.springboot.service.impl;

import com.example.springboot.service.*;
import com.example.springboot.service.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import javax.servlet.http.HttpSession;
import java.util.*;

@Service
public class AssistantServiceImpl implements AssistantService {
    private static final String ADMIN = "admin";
    private static final String DORM_MANAGER = "dormManager";
    private static final String STUDENT = "stu";
    private final List<Capability> capabilities = buildCapabilities();
    private final AssistantLlmClient llmClient;

    public AssistantServiceImpl() {
        this(new DisabledAssistantLlmClient());
    }

    @Autowired
    public AssistantServiceImpl(AssistantLlmClient a) {
        this.llmClient = a == null ? new DisabledAssistantLlmClient() : a;
    }

    @Override
    public AssistantResponse execute(AssistantRequest b, HttpSession c) {
        String e = normalize(b == null ? "" : b.getMessage());
        AssistantResponse f = new AssistantResponse();
        String g = role(c);
        if (e.isEmpty()) {
            f.setIntentType("help");
            f.setMessage(
                    "\u53ef\u4ee5\u8bd5\u8bd5\uff1a\u67e5\u5f20\u4e09\u30013\u53f7\u697c\u7a7a\u5e8a\u4f4d\u3001\u6700\u8fd1\u665a\u5f52\u544a\u8b66\u3001\u65b0\u589e\u516c\u544a\uff1a\u4eca\u665a\u505c\u6c34\u3002");
            f.setActions(suggestionActions(g));
            return f;
        }
        if (isDeleteCommand(e)) {
            f.setIntentType("blocked");
            f.setMessage(
                    "\u5220\u9664\u64cd\u4f5c\u98ce\u9669\u8f83\u9ad8\uff0c\u8bf7\u5728\u5bf9\u5e94\u9875\u9762\u4e2d\u624b\u52a8\u5220\u9664\u3002");
            return f;
        }
        Intent h = detectIntent(e);
        List<Capability> i = matchCapabilities(e, g, h);
        if (!i.isEmpty()) {
            if ("draft".equals(h.type)) {
                buildDraftResponse(f, e, h, i.get(0));
            } else {
                buildQueryResponse(f, e, h, i);
            }
            return f;
        }
        return buildLlmResponse(b, e, g);
    }

    private AssistantResponse buildLlmResponse(AssistantRequest j, String k, String l) {
        AssistantLlmRequest m =
                new AssistantLlmRequest(
                        k,
                        l,
                        j == null ? "" : normalize(j.getCurrentPath()),
                        allowedCapabilitySummaries(l));
        AssistantLlmResponse n = llmClient.complete(m);
        AssistantResponse o = new AssistantResponse();
        o.setIntentType("llm");
        o.setMessage(
                n == null || normalize(n.getMessage()).isEmpty()
                        ? "\u5927\u6a21\u578b\u6682\u65f6\u6ca1\u6709\u8fd4\u56de\u5185\u5bb9\u3002"
                        : n.getMessage());
        if (n != null) {
            for (AssistantSuggestedAction p : n.getSuggestedActions()) {
                addValidatedSuggestion(o, p, l);
            }
        }
        if (!o.getActions().isEmpty()) {
            o.setIntentType("llm_suggested_action");
        }
        return o;
    }

    private void addValidatedSuggestion(AssistantResponse q, AssistantSuggestedAction r, String s) {
        if (r == null || r.getType() == null || r.getModuleKey() == null) {
            return;
        }
        String t = r.getType();
        if (!"navigate".equals(t) && !"setSearch".equals(t) && !"openDraft".equals(t)) {
            return;
        }
        Capability u = capabilityByKey(r.getModuleKey());
        if (u == null || !u.roles.contains(s)) {
            return;
        }
        if ("setSearch".equals(t) && !u.searchable) {
            return;
        }
        if ("openDraft".equals(t) && !u.draftable) {
            return;
        }
        Map<String, Object> v = new LinkedHashMap<>();
        if (r.getPayload() != null) {
            v.putAll(r.getPayload());
        }
        AssistantAction w = action(t, labelFor(t, u), u, v);
        q.getActions().add(w);
        q.getResults()
                .add(
                        new AssistantResult(
                                u.name,
                                u.name + "\u5efa\u8bae",
                                "\u5927\u6a21\u578b\u5efa\u8bae\u7684\u64cd\u4f5c\u5df2\u901a\u8fc7\u6743\u9650\u6821\u9a8c\u3002",
                                u.route,
                                new LinkedHashMap<>(w.getPayload())));
    }

    private String labelFor(String x, Capability y) {
        if ("setSearch".equals(x)) {
            return "\u641c\u7d22" + y.name;
        }
        if ("openDraft".equals(x)) {
            return "\u751f\u6210\u8349\u7a3f";
        }
        return "\u6253\u5f00" + y.name;
    }

    private void buildQueryResponse(
            AssistantResponse z, String aa, Intent ab, List<Capability> ac) {
        z.setIntentType("query");
        String ad = extractQueryKeyword(aa, ab);
        for (Capability ae : ac) {
            Map<String, Object> af = new LinkedHashMap<>();
            af.put("search", ad);
            af.put("moduleKey", ae.key);
            z.getResults()
                    .add(
                            new AssistantResult(
                                    ae.name,
                                    ae.name + "\u67e5\u8be2",
                                    ad.isEmpty()
                                            ? "\u6253\u5f00"
                                                    + ae.name
                                                    + "\u9875\u9762\u67e5\u770b\u6570\u636e"
                                            : "\u5728" + ae.name + "\u4e2d\u641c\u7d22\uff1a" + ad,
                                    ae.route,
                                    af));
            z.getActions()
                    .add(action("navigate", "\u6253\u5f00" + ae.name, ae, Collections.emptyMap()));
            if (ae.searchable) {
                z.getActions()
                        .add(
                                action(
                                        "setSearch",
                                        "\u641c\u7d22" + ae.name,
                                        ae,
                                        mapOf("search", ad)));
            }
        }
        z.setMessage(
                "\u4e3a\u4f60\u627e\u5230 "
                        + ac.size()
                        + " \u4e2a\u53ef\u7528\u6a21\u5757\uff0c\u5df2\u51c6\u5907\u597d\u8df3\u8f6c\u548c\u5feb\u901f\u641c\u7d22\u3002");
    }

    private void buildDraftResponse(AssistantResponse ag, String ah, Intent ai, Capability aj) {
        ag.setIntentType("draft");
        Map<String, Object> ak = extractDraftPayload(ah, aj, ai);
        ag.getResults()
                .add(
                        new AssistantResult(
                                aj.name,
                                aj.name + "\u8349\u7a3f",
                                "\u5df2\u6839\u636e\u4f60\u7684\u63cf\u8ff0\u751f\u6210\u8349\u7a3f\uff0c\u8bf7\u5230\u9875\u9762\u786e\u8ba4\u540e\u518d\u4fdd\u5b58\u3002",
                                aj.route,
                                ak));
        ag.getActions()
                .add(action("navigate", "\u6253\u5f00" + aj.name, aj, Collections.emptyMap()));
        ag.getActions().add(action("openDraft", "\u751f\u6210\u8349\u7a3f", aj, ak));
        ag.setMessage(
                "\u5df2\u51c6\u5907"
                        + aj.name
                        + "\u8349\u7a3f\uff0c\u4e0d\u4f1a\u81ea\u52a8\u4fdd\u5b58\uff0c\u8bf7\u786e\u8ba4\u540e\u624b\u52a8\u63d0\u4ea4\u3002");
    }

    private List<Capability> matchCapabilities(String al, String am, Intent an) {
        List<Capability> ao = new ArrayList<>();
        for (Capability ap : capabilities) {
            if (!ap.roles.contains(am)) {
                continue;
            }
            if ("draft".equals(an.type) && !ap.draftable) {
                continue;
            }
            if (ap.matches(al) || ap.key.equals(an.targetKey)) {
                ao.add(ap);
            }
        }
        if (ao.isEmpty() && "query".equals(an.type) && an.localCommand) {
            for (Capability aq : capabilities) {
                if (aq.roles.contains(am) && aq.searchable) {
                    ao.add(aq);
                }
            }
        }
        return ao.size() > 4 ? ao.subList(0, 4) : ao;
    }

    private Intent detectIntent(String ar) {
        boolean as =
                ar.contains("\u65b0\u589e")
                        || ar.contains("\u6dfb\u52a0")
                        || ar.contains("\u7533\u8bf7")
                        || ar.contains("\u767b\u8bb0");
        boolean at =
                ar.startsWith("\u67e5")
                        || ar.startsWith("\u67e5\u8be2")
                        || ar.startsWith("\u641c")
                        || ar.contains("\u6700\u8fd1")
                        || ar.contains("\u6700\u65b0");
        return new Intent(as ? "draft" : "query", detectTargetKey(ar), as || at);
    }

    private String detectTargetKey(String au) {
        for (Capability av : capabilities) {
            if (av.matches(au)) {
                return av.key;
            }
        }
        return "";
    }

    private Map<String, Object> extractDraftPayload(String aw, Capability ax, Intent ay) {
        String az = stripDraftPrefix(aw);
        Map<String, Object> ba = new LinkedHashMap<>();
        if ("notice".equals(ax.key)) {
            ba.put("title", az);
            ba.put("content", az);
        } else if ("repair".equals(ax.key) || "applyRepair".equals(ax.key)) {
            ba.put("title", az);
            ba.put("content", az);
            Integer bb = firstNumber(aw);
            if (bb != null) {
                ba.put("dormRoomId", bb);
            }
        } else if ("forum".equals(ax.key) || "forumManage".equals(ax.key)) {
            ba.put("title", az);
            ba.put("content", az);
        } else if ("access".equals(ax.key) || "visitor".equals(ax.key)) {
            ba.put("remark", az);
            Integer bc = firstNumber(aw);
            if (bc != null) {
                ba.put("dormRoomId", bc);
            }
        } else {
            ba.put("keyword", az);
        }
        ba.put("moduleKey", ax.key);
        ba.put("intentTarget", ay.targetKey);
        return ba;
    }

    private String stripDraftPrefix(String bd) {
        String be =
                bd.replaceFirst(
                        "^(\u8bf7\u5e2e\u6211|\u5e2e\u6211|\u6211\u8981|\u6211\u60f3)?(\u65b0\u589e|\u6dfb\u52a0|\u7533\u8bf7|\u767b\u8bb0)",
                        "");
        int bf = Math.max(be.lastIndexOf("\uff1a"), be.lastIndexOf(":"));
        if (bf >= 0 && bf + 1 < be.length()) {
            be = be.substring(bf + 1);
        }
        return be.trim().isEmpty() ? bd.trim() : be.trim();
    }

    private String extractQueryKeyword(String bg, Intent bh) {
        String bi =
                bg.replaceFirst(
                        "^(\u5e2e\u6211|\u8bf7\u5e2e\u6211)?(\u67e5\u8be2|\u67e5\u627e|\u641c\u7d22|\u67e5|\u770b\u4e00\u4e0b|\u770b\u770b)",
                        "");
        bi =
                bi.replaceFirst(
                        "^(\u67e5\u8be2|\u67e5\u627e|\u641c\u7d22|\u67e5|\u770b\u4e00\u4e0b|\u770b\u770b)",
                        "");
        for (Capability bj : capabilities) {
            for (String bk : bj.keywords) {
                if (!bk.equals(bi)) {
                    bi = bi.replace(bk, "");
                }
            }
        }
        bi = bi.replace("\u6700\u8fd1", "").replace("\u6700\u65b0", "").trim();
        return bi.isEmpty() ? bg.trim() : bi;
    }

    private boolean isDeleteCommand(String bl) {
        return bl.contains("\u5220\u9664")
                || bl.contains("\u79fb\u9664")
                || bl.toLowerCase(Locale.ROOT).contains("delete");
    }

    private String normalize(String bm) {
        return bm == null ? "" : bm.trim();
    }

    private String role(HttpSession bn) {
        Object bo = bn == null ? null : bn.getAttribute("Identity");
        return bo == null ? "" : bo.toString();
    }

    private AssistantAction action(String bp, String bq, Capability br, Map<String, Object> bs) {
        Map<String, Object> bt = new LinkedHashMap<>(bs);
        bt.putIfAbsent("moduleKey", br.key);
        return new AssistantAction(bp, bq, br.name, br.route, bt);
    }

    private List<AssistantAction> suggestionActions(String bu) {
        List<AssistantAction> bv = new ArrayList<>();
        for (Capability bw : capabilities) {
            if (bw.roles.contains(bu)) {
                bv.add(action("navigate", "\u6253\u5f00" + bw.name, bw, Collections.emptyMap()));
            }
            if (bv.size() == 3) {
                break;
            }
        }
        return bv;
    }

    private List<Map<String, Object>> allowedCapabilitySummaries(String bx) {
        List<Map<String, Object>> by = new ArrayList<>();
        for (Capability bz : capabilities) {
            if (!bz.roles.contains(bx)) {
                continue;
            }
            Map<String, Object> ca = new LinkedHashMap<>();
            ca.put("moduleKey", bz.key);
            ca.put("name", bz.name);
            ca.put("route", bz.route);
            ca.put("searchable", bz.searchable);
            ca.put("draftable", bz.draftable);
            by.add(ca);
        }
        return by;
    }

    private Capability capabilityByKey(String cb) {
        for (Capability cc : capabilities) {
            if (cc.key.equals(cb)) {
                return cc;
            }
        }
        return null;
    }

    private Integer firstNumber(String cd) {
        String ce = cd.replaceAll("^.*?(\\d+).*$", "$1");
        if (ce.equals(cd)) {
            return null;
        }
        try {
            return Integer.valueOf(ce);
        } catch (NumberFormatException cf) {
            return null;
        }
    }

    private Map<String, Object> mapOf(String cg, Object ch) {
        Map<String, Object> ci = new LinkedHashMap<>();
        ci.put(cg, ch);
        return ci;
    }

    private List<Capability> buildCapabilities() {
        List<Capability> cj = new ArrayList<>();
        Set<String> ck = setOf(ADMIN, DORM_MANAGER);
        cj.add(
                new Capability(
                        "student",
                        "\u5b66\u751f\u4fe1\u606f",
                        "/stuInfo",
                        setOf(ADMIN),
                        true,
                        true,
                        "\u5b66\u751f",
                        "\u5b66\u53f7",
                        "\u59d3\u540d",
                        "\u5f20\u4e09"));
        cj.add(
                new Capability(
                        "dormManager",
                        "\u5bbf\u7ba1\u4fe1\u606f",
                        "/dormManagerInfo",
                        setOf(ADMIN),
                        true,
                        true,
                        "\u5bbf\u7ba1",
                        "\u7ba1\u7406\u5458"));
        cj.add(
                new Capability(
                        "building",
                        "\u697c\u5b87\u4fe1\u606f",
                        "/buildingInfo",
                        ck,
                        true,
                        true,
                        "\u697c\u5b87",
                        "\u697c\u680b",
                        "\u53f7\u697c",
                        "\u5bbf\u820d\u697c"));
        cj.add(
                new Capability(
                        "room",
                        "\u623f\u95f4\u4fe1\u606f",
                        "/roomInfo",
                        ck,
                        true,
                        true,
                        "\u623f\u95f4",
                        "\u5bbf\u820d",
                        "\u7a7a\u5e8a",
                        "\u5e8a\u4f4d",
                        "\u53f7\u697c"));
        cj.add(
                new Capability(
                        "utility",
                        "\u6c34\u7535\u7ba1\u7406",
                        "/utilityInfo",
                        ck,
                        true,
                        false,
                        "\u6c34\u7535",
                        "\u7528\u7535",
                        "\u7528\u6c34",
                        "\u7535\u8d39",
                        "\u544a\u8b66"));
        cj.add(
                new Capability(
                        "access",
                        "\u51fa\u5165\u7ba1\u7406",
                        "/accessInfo",
                        ck,
                        true,
                        true,
                        "\u51fa\u5165",
                        "\u665a\u5f52",
                        "\u8fd4\u6821",
                        "\u5927\u4ef6",
                        "\u7269\u54c1"));
        cj.add(
                new Capability(
                        "notice",
                        "\u516c\u544a\u4fe1\u606f",
                        "/noticeInfo",
                        setOf(ADMIN),
                        true,
                        true,
                        "\u516c\u544a",
                        "\u901a\u77e5"));
        cj.add(
                new Capability(
                        "forumManage",
                        "\u5e16\u5b50\u7ba1\u7406",
                        "/forumManageInfo",
                        ck,
                        true,
                        true,
                        "\u5e16\u5b50",
                        "\u8bba\u575b",
                        "\u793e\u533a"));
        cj.add(
                new Capability(
                        "adjustRoom",
                        "\u8c03\u5bbf\u7533\u8bf7",
                        "/adjustRoomInfo",
                        ck,
                        true,
                        true,
                        "\u8c03\u5bbf",
                        "\u6362\u5bbf",
                        "\u6362\u623f"));
        cj.add(
                new Capability(
                        "repair",
                        "\u62a5\u4fee\u4fe1\u606f",
                        "/repairInfo",
                        ck,
                        true,
                        true,
                        "\u62a5\u4fee",
                        "\u7ef4\u4fee",
                        "\u4fee\u7406"));
        cj.add(
                new Capability(
                        "visitor",
                        "\u8bbf\u5ba2\u7ba1\u7406",
                        "/visitorInfo",
                        ck,
                        true,
                        true,
                        "\u8bbf\u5ba2",
                        "\u6765\u8bbf"));
        cj.add(
                new Capability(
                        "self",
                        "\u4e2a\u4eba\u4fe1\u606f",
                        "/selfInfo",
                        setOf(ADMIN, DORM_MANAGER, STUDENT),
                        false,
                        false,
                        "\u4e2a\u4eba",
                        "\u8d44\u6599",
                        "\u8d26\u6237"));
        cj.add(
                new Capability(
                        "myRoom",
                        "\u6211\u7684\u5bbf\u820d",
                        "/myRoomInfo",
                        setOf(STUDENT),
                        false,
                        false,
                        "\u6211\u7684\u5bbf\u820d",
                        "\u5bbf\u820d"));
        cj.add(
                new Capability(
                        "forum",
                        "\u6821\u56ed\u793e\u533a",
                        "/forumInfo",
                        setOf(STUDENT),
                        true,
                        true,
                        "\u8bba\u575b",
                        "\u793e\u533a",
                        "\u5e16\u5b50"));
        cj.add(
                new Capability(
                        "applyRepair",
                        "\u62a5\u4fee\u7533\u8bf7",
                        "/applyRepairInfo",
                        setOf(STUDENT),
                        true,
                        true,
                        "\u62a5\u4fee",
                        "\u7ef4\u4fee",
                        "\u4fee\u7406"));
        cj.add(
                new Capability(
                        "applyChangeRoom",
                        "\u8c03\u5bbf\u7533\u8bf7",
                        "/applyChangeRoom",
                        setOf(STUDENT),
                        true,
                        true,
                        "\u8c03\u5bbf",
                        "\u6362\u5bbf",
                        "\u6362\u623f"));
        return cj;
    }

    private Set<String> setOf(String... cl) {
        return new LinkedHashSet<>(Arrays.asList(cl));
    }

    private static class Intent {
        private final String type;
        private final String targetKey;
        private final boolean localCommand;

        private Intent(String cm, String cn, boolean co) {
            this.type = cm;
            this.targetKey = cn;
            this.localCommand = co;
        }
    }

    private static class Capability {
        private final String key;
        private final String name;
        private final String route;
        private final Set<String> roles;
        private final boolean searchable;
        private final boolean draftable;
        private final List<String> keywords;

        private Capability(
                String cp,
                String cq,
                String cr,
                Set<String> cs,
                boolean ct,
                boolean cu,
                String... cv) {
            this.key = cp;
            this.name = cq;
            this.route = cr;
            this.roles = cs;
            this.searchable = ct;
            this.draftable = cu;
            this.keywords = Arrays.asList(cv);
        }

        private boolean matches(String cw) {
            for (String cx : keywords) {
                if (cw.contains(cx)) {
                    return true;
                }
            }
            return false;
        }
    }

    private static class DisabledAssistantLlmClient implements AssistantLlmClient {
        @Override
        public AssistantLlmResponse complete(AssistantLlmRequest cy) {
            return new AssistantLlmResponse(
                    "\u672a\u914d\u7f6e LLM_API_KEY\uff0c\u65e0\u6cd5\u8c03\u7528\u5927\u6a21\u578b\u3002",
                    Collections.emptyList());
        }
    }
}
