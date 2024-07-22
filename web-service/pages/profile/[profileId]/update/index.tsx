import LayoutConst from "@/shared/constants/LayoutConst";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import React, {Fragment, useEffect, useMemo, useState} from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import CreateForm, {ProfileFormData} from "@/pages/profile/create/_components/CreateForm";
import ProfileType from "@/shared/constants/ProfileType";
import {Option} from "@/shared/layout-components/input/u-select";
import {useRouter} from "next/router";
import ProfileLocation from "@/shared/constants/ProfileLocation";
import ProxyService from "@/services/proxy.service";
import ShopService from "@/services/shop.service";
import GroupService from "@/services/group.service";
import ProfileService from "@/services/profile.service";
import ToastUtil from "@/shared/utils/toast.util";
import LoadingButton from "@/shared/layout-components/buttons/loading-button";

const ProfileUpdate = () => {

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const [data, setData] = useState<ProfileFormData>({
    phoneNumber: "",
    description: "",
    proxyId: "",
    groupId: "",
    shopId: "",
    type: ProfileType.TELEGRAM,
  })

  const [loading, setLoading] = useState(false);

  const [firstRender, setFirstRender] = useState(false);

  const [profileLoaded, setProfileLoaded] = useState(false);

  const [proxyOptions, setProxyOptions] = useState<Option[]>([]);

  const [shopOptions, setShopOptions] = useState<Option[]>([]);

  const [groupOptions, setGroupOptions] = useState<Option[]>([]);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const router = useRouter();

  const profileId = router.query.profileId as string;

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const typeOptions = useMemo(() => {
    return Object.values(ProfileType).map((value) => ({value: value, label: value}))
  }, [])

  const locationOptions = useMemo(() => {
    return Object.values(ProfileLocation).map((value) => ({value: value, label: value}))
  }, [])

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  useEffect(() => {
    Promise.all([
      // Fetch all proxies
      ProxyService.getAllProxies().then((data) => setProxyOptions(ProxyService.toOptions(data))),

      // Fetch all shops
      ShopService.getAllShops().then((data) => setShopOptions(ShopService.toOptions(data))),

      // Fetch all groups
      GroupService.getAllGroups().then((data) => setGroupOptions(GroupService.toOptions(data)))
    ]).then(() => setFirstRender(true))
  }, [])

  useEffect(() => {
    if (!profileId || !firstRender) {
      return;
    }
    handleGetProfile();
    console.log("ddd", groupOptions)
  }, [firstRender, profileId]);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const handleGetProfile = () => {
    setLoading(true);
    ProfileService.getProfile(profileId)
      .then((data) => {
        setData({
          phoneNumber: data.phoneNumber,
          description: data.description ?? "",
          proxyId: data.proxy?.proxyId,
          groupId: data.group?.groupId,
          shopId: data.shop?.shopId,
          type: data.type,
          status: data.status,
          location: data.location
        })
        setProfileLoaded(true);
      })
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false))
  }

  const handleUpdate = () => {
    setLoading(true);
    ProfileService.update(profileId, data)
      .then(() => ToastUtil.success("Profile updated successfully"))
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false))
  }

  return (
    <Fragment>
      <Seo title={"Update Profile"}/>
      <PageHeader
        currentPage={"Update Profile"}
        mainPage={"Update Profile"}
        activePage={"Profiles"}
        activePageLink={PathConst.PROFILE.LIST}
      />

      <FullWidthLayout>
        <div className="box-header justify-between">
          <div className="box-title">
            Profile
          </div>
        </div>


        <div className="box-body">
          {firstRender && profileLoaded && (
            <CreateForm
              data={data}
              setData={setData}
              proxyOptions={proxyOptions}
              shopOptions={shopOptions}
              groupOptions={groupOptions}
              typeOptions={typeOptions}
              locationOptions={locationOptions}
              disabled={loading}
            />
          )}
        </div>

        <div className="box-footer">
          <LoadingButton
            loading={loading}
            label={"Update"}
            onClick={handleUpdate}
            className="ti-btn-primary btn-wave ms-auto float-right"
          />
        </div>

      </FullWidthLayout>
    </Fragment>
  )
}

ProfileUpdate.layout = LayoutConst.CONTENT;

export default ProfileUpdate;
