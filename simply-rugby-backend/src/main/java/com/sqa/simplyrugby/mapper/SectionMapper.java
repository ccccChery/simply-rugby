package com.sqa.simplyrugby.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqa.simplyrugby.entity.Section;
import com.sqa.simplyrugby.vo.TeamSectionOptionVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SectionMapper extends BaseMapper<Section> {

    @Select("""
            SELECT id,
                   name,
                   section_type AS sectionType,
                   description
            FROM sections
            ORDER BY FIELD(section_type, 'SENIOR', 'JUNIOR'), name ASC
            """)
    List<TeamSectionOptionVO> selectSectionOptions();
}
