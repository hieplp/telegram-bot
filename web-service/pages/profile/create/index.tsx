import LayoutConst from "@/shared/constants/LayoutConst";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import React, {Fragment, useEffect, useMemo, useState} from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import LoadingButton from "@/shared/layout-components/buttons/loading-button";
import CreateForm, {ProfileFormData} from "@/pages/profile/create/_components/CreateForm";
import ProfileType from "@/shared/constants/ProfileType";
import {useRouter} from "next/router";
import {Option} from "@/shared/layout-components/input/u-select";
import ShopService from "@/services/shop.service";
import GroupService from "@/services/group.service";
import ProxyService from "@/services/proxy.service";
import ProfileService from "@/services/profile.service";
import ToastUtil from "@/shared/utils/toast.util";
import ProfileLocation from "@/shared/constants/ProfileLocation";

const ProfileCreate = () => {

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

  const [proxyOptions, setProxyOptions] = useState<Option[]>([]);

  const [shopOptions, setShopOptions] = useState<Option[]>([]);

  const [groupOptions, setGroupOptions] = useState<Option[]>([]);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const router = useRouter();

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const typeOptions = useMemo(() => {
    return Object.values(ProfileType).map((value) => ({value: value, label: value}))
  }, [])

  const locationOptions = useMemo(() => {
    return Object.values(ProfileLocation).map((value) => ({value: value, label: value}))
  }, [])

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  useEffect(() => {
    // Fetch all proxies
    ProxyService.getAllProxies().then((data) => setProxyOptions(ProxyService.toOptions(data)));

    // Fetch all shops
    ShopService.getAllShops().then((data) => setShopOptions(ShopService.toOptions(data)));

    // Fetch all groups
    GroupService.getAllGroups().then((data) => setGroupOptions(GroupService.toOptions(data)));
  }, [])

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const handleCreate = () => {
    setLoading(true);
    ProfileService.create(data)
      .then(() => {
        ToastUtil.success("Profile created successfully");
        router.push(PathConst.PROFILE.LIST)
          .then(() => {
          })
      })
      .catch((error) => ToastUtil.error(error))
      .finally(() => {
        setLoading(false);
      })
  }

  return (
    <Fragment>
      <Seo title={"Create Profile"}/>
      <PageHeader
        currentPage={"Create Profile"}
        mainPage={"Create Profile"}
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
        </div>

        <div className="box-footer">
          <LoadingButton
            loading={loading}
            label={"Create"}
            onClick={handleCreate}
            className="ti-btn-primary btn-wave ms-auto float-right"
          />
        </div>

      </FullWidthLayout>
    </Fragment>
  )
}

ProfileCreate.layout = LayoutConst.CONTENT;

export default ProfileCreate;
