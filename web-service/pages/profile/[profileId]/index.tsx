import LayoutConst from "@/shared/constants/LayoutConst";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import React, {Fragment, useEffect, useState} from "react";
import Profile from "@/shared/types/profile.t";
import {useRouter} from "next/router";
import ProfileService from "@/services/profile.service";
import ToastUtil from "@/shared/utils/toast.util";
import OverviewProfile from "@/pages/profile/[profileId]/_components/OverviewProfile";

const ProfileDetail = () => {

  const [profile, setProfile] = useState<Profile>();

  const [loading, setLoading] = useState(false);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const router = useRouter();

  const profileId = router.query.profileId as string;

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  useEffect(() => {
    if (!profileId) {
      return;
    }

    handleGetProfile();
  }, [profileId]);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const handleGetProfile = () => {
    setLoading(true);
    ProfileService.getProfile(profileId)
      .then((response) => {
        setProfile(response);
      })
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false))
  }

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  return (
    <Fragment>
      <Seo title="Profile"/>
      <PageHeader
        currentPage="Profile"
        mainPage="Profile"
        activePage="Profiles"
        activePageLink={PathConst.PROFILE.LIST}
      />

      {profile && (
        <Fragment>
          <OverviewProfile profile={profile}/>
        </Fragment>
      )}

    </Fragment>
  )
}

ProfileDetail.layout = LayoutConst.CONTENT;

export default ProfileDetail;
