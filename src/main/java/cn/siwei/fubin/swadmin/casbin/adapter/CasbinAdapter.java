package cn.siwei.fubin.swadmin.casbin.adapter;


import cn.siwei.fubin.swadmin.casbin.mapper.CasbinMapper;
import cn.siwei.fubin.swadmin.casbin.model.CasbinModel;
import org.casbin.jcasbin.model.Assertion;
import org.casbin.jcasbin.model.Model;
import org.casbin.jcasbin.persist.Adapter;
import org.casbin.jcasbin.persist.BatchAdapter;
import org.casbin.jcasbin.persist.Helper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.*;

@Service
public class CasbinAdapter implements Adapter, BatchAdapter {


    @Autowired
    CasbinMapper aMapper;

    @Override
    public void loadPolicy(Model model) {

//        ApiCasbinMapper oMapper = getApiMapper();

        List<CasbinModel> OrzCasbinModels = aMapper.loadAll();

        for (CasbinModel casbinModel : OrzCasbinModels) {
            loadPolicyLine(casbinModel,model);
        }

    }


//    private ApiCasbinMapper getApiMapper(){
//        ApiCasbinMapper oMapper =  SpringUtils.getBean(ApiCasbinMapper.class);
//        return oMapper;
//    }

    private static void loadPolicyLine(CasbinModel line, Model model){
        String lineText = line.getPtype();
        if (line.getV0() != null) {
            lineText += ", " + line.getV0();
        }
        if (line.getV1() != null) {
            lineText += ", " + line.getV1();
        }
        if (line.getV2() != null) {
            lineText += ", " + line.getV2();
        }
        if (line.getV3() != null) {
            lineText += ", " + line.getV3();
        }
        if (line.getV4() != null) {
            lineText += ", " + line.getV4();
        }
        if (line.getV5() != null) {
            lineText += ", " + line.getV5();
        }
        Helper.loadPolicyLine(lineText,model);
    }

    @Override
    public void savePolicy(Model model) {

//        ApiCasbinMapper oMapper = getApiMapper();

        for (Map.Entry<String, Assertion> entry : model.model.get("p").entrySet()) {
            String ptype = entry.getKey();
            Assertion ast = entry.getValue();

            for (List<String> rule : ast.policy) {
                CasbinModel line = savePolicyLine(ptype, rule);
                aMapper.insertData(line);
            }
        }

        for (Map.Entry<String, Assertion> entry : model.model.get("g").entrySet()) {
            String ptype = entry.getKey();
            Assertion ast = entry.getValue();

            for (List<String> rule : ast.policy) {
                CasbinModel line = savePolicyLine(ptype, rule);
                aMapper.insertData(line);
            }
        }

    }


    private CasbinModel savePolicyLine(String ptype, List<String> rule) {

        CasbinModel line = new CasbinModel();

        line.setPtype(ptype);

        if (rule.size() > 0) {
            line.setV0(rule.get(0));
        }
        if (rule.size() > 1) {
            line.setV1(rule.get(1));
        }
        if (rule.size() > 2) {
            line.setV2(rule.get(2));
        }
        if (rule.size() > 3) {
            line.setV3(rule.get(3));
        }
        if (rule.size() > 4) {
            line.setV4(rule.get(4));
        }
        if (rule.size() > 5) {
            line.setV5(rule.get(5));
        }

        return line;
    }


    @Override
    public void addPolicy(String sec, String ptype, List<String> rule) {
        if(CollectionUtils.isEmpty(rule)) return;
//        ApiCasbinMapper oMapper = getApiMapper();
        CasbinModel line = savePolicyLine(ptype, rule);
        aMapper.insertData(line);
    }


//    @Override
//    public void addPolicies(String sec, String ptype, List<List<String>> ruleList) {
//        if(CollectionUtils.isEmpty(ruleList)) return;
////        ApiCasbinMapper oMapper = getApiMapper();
//        for (List<String> strings : ruleList) {
//            ApiCasbinModel line = savePolicyLine(ptype, rule);
//            aMapper.insertData(line);
//        }
//
//    }

    @Override
    public void removePolicy(String sec, String ptype, List<String> rule) {
        removeFilteredPolicy(sec, ptype, 0, rule.toArray(new String[0]));
    }

    @Override
    public void removeFilteredPolicy(String sec, String ptype, int fieldIndex, String... fieldValues) {
        List<String> values = Optional.ofNullable(Arrays.asList(fieldValues)).orElse(new ArrayList<>());
        if(CollectionUtils.isEmpty(values)) return;
//        ApiCasbinMapper oMapper = getApiMapper();
        aMapper.deleteData(ptype, values);

    }


    @Override
    public void addPolicies(String sec, String ptype, List<List<String>> rules) {
        for (List<String> rule : rules) {
            addPolicy(sec,ptype,rule);
        }
    }

    @Override
    public void removePolicies(String sec, String ptype, List<List<String>> rules) {
        for (List<String> rule : rules) {
            removePolicy(sec,ptype,rule);
        }
    }
}
