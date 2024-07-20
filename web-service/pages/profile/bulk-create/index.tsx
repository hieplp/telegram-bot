import LayoutConst from "@/shared/constants/LayoutConst";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import React, {Fragment, useEffect, useMemo, useState} from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import QuickAddForm from "@/pages/profile/bulk-create/_components/QuickAddForm";
import {Option} from "@/shared/layout-components/input/u-select";
import {useRouter} from "next/router";
import ProxyService from "@/services/proxy.service";
import ShopService from "@/services/shop.service";
import GroupService from "@/services/group.service";
import {ProfileFormData} from "@/pages/profile/create/_components/CreateForm";
import LoadingButton from "@/shared/layout-components/buttons/loading-button";
import BulkCreateForm from "@/pages/profile/bulk-create/_components/BulkCreateForm";
import ProfileType from "@/shared/constants/ProfileType";
import ProfileLocation from "@/shared/constants/ProfileLocation";
import ProfileService from "@/services/profile.service";
import ToastUtil from "@/shared/utils/toast.util";

const ProfileBulkCreate = () => {

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const [profiles, setProfiles] = useState<ProfileFormData[]>([]);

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
    ProfileService.bulkCreate(profiles)
      .then(() => {
        ToastUtil.success("Profiles created successfully");
        router.push(PathConst.PROFILE.LIST).then(() => {
        });
      })
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false));
  }

  return (
    <Fragment>
      <Seo title={"Create Bulk Profiles"}/>
      <PageHeader
        currentPage={"Create Bulk Profiles"}
        mainPage={"Create Bulk Profiles"}
        activePage={"Profiles"}
        activePageLink={PathConst.PROFILE.LIST}
      />

      <QuickAddForm
        setProfiles={setProfiles}
        proxyOptions={proxyOptions}
        shopOptions={shopOptions}
        groupOptions={groupOptions}
        typeOptions={typeOptions}
        locationOptions={locationOptions}
        disabled={loading}
      />

      <FullWidthLayout>
        <div className="box-header justify-between">
          <div className="box-title">
            Profiles
          </div>
        </div>

        <div className="box-body">
          <BulkCreateForm
            profiles={profiles}
            disabled={loading}
            shopOptions={shopOptions}
            groupOptions={groupOptions}
            proxyOptions={proxyOptions}
            typeOptions={typeOptions}
            locationOptions={locationOptions}
          />
        </div>

        <div className="box-footer">
          <LoadingButton
            loading={loading}
            label={"Create Profiles"}
            onClick={handleCreate}
            className="ti-btn-primary btn-wave ms-auto float-right"
          />
        </div>

      </FullWidthLayout>
    </Fragment>
  )
}

ProfileBulkCreate.layout = LayoutConst.CONTENT

export default ProfileBulkCreate
