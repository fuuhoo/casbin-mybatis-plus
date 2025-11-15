package cn.siwei.fubin.swadmin.casbin.mapper;

import cn.siwei.fubin.swadmin.casbin.model.CasbinModel;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Mapper
public interface CasbinMapper extends BaseMapper<CasbinModel> {

    @Select("select * from casbin_model")
    List<CasbinModel> loadAll();


    @Insert("<script>" +
            "INSERT  INTO casbin_model(ptype,v0,v1,v2,v3,v4,v5) " +
            "select #{ptype},#{v0},#{v1},#{v2},#{v3},#{v4},#{v5} from dual" +
            " where not exists " +
            "(select 1 from casbin_model where  ptype=#{ptype} " +
            " <when test='v0!=null'> and v0=#{v0} </when>" +
            " <when test='v1!=null'> and v1=#{v1} </when>" +
            " <when test='v2!=null'> and v2=#{v2} </when>" +
            " <when test='v3!=null'> and v3=#{v3} </when>" +
            " <when test='v4!=null'> and v4=#{v4} </when>" +
            " <when test='v5!=null'> and v5=#{v5} </when>" +
            ")" +
            "</script>")
    void insertData(CasbinModel line);


    @Insert("<script>" +
            "DELETE FROM casbin_model WHERE ptype = #{ptype}" +
            "<foreach collection=\"list\" item=\"item1\" index=\"index\"  separator=\" \">" +
            "AND v#{index} = #{item1}" +
            "</foreach>" +
            "</script>")
    void deleteData(@Param("ptype") String ptype, @Param("list") List<String> rules);

}
