import LayoutConst from "@/shared/constants/LayoutConst";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import React, {Fragment, useState} from "react";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import GroupType from "@/shared/constants/GroupType";
import CreateForm, {GroupFormData} from "@/pages/profile-group/create/_components/CreateForm";
import {useRouter} from "next/router";
import LoadingButton from "@/shared/layout-components/buttons/loading-button";
import ToastUtil from "@/shared/utils/toast.util";
import GroupService from "@/services/group.service";

const ProfileGroupCreate = () => {

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const [data, setData] = useState<GroupFormData>({
    name: "",
    description: "",
    type: GroupType.TELEGRAM
  });

  const [loading, setLoading] = useState(false);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const router = useRouter()

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const handleCreate = () => {
    setLoading(true);
    GroupService.create(data)
      .then(() => {
        ToastUtil.success("Group created successfully");
        // Redirect to provider list
        router.push(PathConst.PROFILE_GROUP.LIST)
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

        <div className="box-body">
          <CreateForm
            data={data}
            setData={setData}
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

ProfileGroupCreate.layout = LayoutConst.CONTENT;

export default ProfileGroupCreate;
