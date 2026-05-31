package com.sqa.simplyrugby.vo;

import com.sqa.simplyrugby.entity.Banner;
import lombok.Data;

import java.util.List;

@Data
public class PublicHomeOverviewVO {

    private List<Banner> banners;

    private List<HomePlayerCardPublicVO> playerCards;

    private List<PublicHomeFixtureVO> upcomingFixtures;
}
