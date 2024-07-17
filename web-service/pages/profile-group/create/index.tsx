import LayoutConst from "@/shared/constants/LayoutConst";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import React, {Fragment} from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";

const ProfileGroupCreate = () => {
  return (
    <Fragment>
      <Seo title={"Create Group"}/>
      <PageHeader
        currentPage={"Create Group"}
        mainPage={"Create Group"}
        activePage={"Groups"}
        activePageLink={PathConst.PROFILE_GROUP.LIST}
      />

      <FullWidthLayout>
        <div className="box-header justify-between">
          <div className="box-title">
            Group
          </div>
        </div>
      </FullWidthLayout>

    </Fragment>
  )
}

ProfileGroupCreate.layout = LayoutConst.CONTENT;

export default ProfileGroupCreate;
