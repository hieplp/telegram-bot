import LayoutConst from "@/shared/constants/LayoutConst";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import React, {Fragment, useEffect, useState} from "react";
import Group from "@/shared/types/group.t";
import {useRouter} from "next/router";
import GroupService from "@/services/group.service";
import ToastUtil from "@/shared/utils/toast.util";
import OverviewGroup from "@/pages/profile-group/[groupId]/_components/OverviewGroup";
import ProfileTableWidget from "@/pages/profile-group/[groupId]/_components/ProfileTableWidget";

const ProfileGroupDetail = () => {

  const [group, setGroup] = useState<Group>()

  const [loading, setLoading] = useState(false);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const router = useRouter()

  const groupId = router.query.groupId as string;

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  useEffect(() => {
    handleGetGroup();
  }, [groupId])

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const handleGetGroup = () => {
    setLoading(true);
    GroupService.getGroup(groupId)
      .then((group) => {
        setGroup(group)
      })
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false))
  }

  return (
    <Fragment>
      <Seo title={"Profile Group"}/>
      <PageHeader
        currentPage={"Profile Group"}
        mainPage={"Profile Group"}
        activePage={"Groups"}
        activePageLink={PathConst.PROFILE_GROUP.LIST}
      />

      {group && (
        <Fragment>
          <OverviewGroup group={group}/>
          <ProfileTableWidget groupId={groupId}/>
        </Fragment>
      )}

    </Fragment>
  )
}

ProfileGroupDetail.layout = LayoutConst.CONTENT;

export default ProfileGroupDetail;
