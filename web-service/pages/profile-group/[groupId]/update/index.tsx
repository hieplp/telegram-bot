import {Fragment, useEffect, useState} from "react";
import CreateForm, {GroupFormData} from "@/pages/profile-group/create/_components/CreateForm";
import GroupType from "@/shared/constants/GroupType";
import {useRouter} from "next/router";
import GroupService from "@/services/group.service";
import ToastUtil from "@/shared/utils/toast.util";
import Seo from "@/shared/layout-components/seo/seo";
import PageHeader from "@/shared/layout-components/page-header/pageHeader";
import PathConst from "@/shared/constants/PathConst";
import {FullWidthLayout} from "@/shared/layout-components/layout/full-width-layout";
import LoadingButton from "@/shared/layout-components/buttons/loading-button";
import LayoutConst from "@/shared/constants/LayoutConst";

const ProfileGroupUpdate = () => {

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const [data, setData] = useState<GroupFormData>({
    name: "",
    description: "",
    type: GroupType.TELEGRAM
  });

  const [loading, setLoading] = useState(false);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const router = useRouter()

  const groupId = router.query.groupId as string;

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  useEffect(() => {
    if (!groupId) {
      return;
    }
    handleGetGroup();
  }, [groupId]);

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

  const handleGetGroup = () => {
    setLoading(true);
    GroupService.getGroup(groupId)
      .then((group) => {
        setData({
          name: group.name,
          description: group.description,
          type: group.type,
          status: group.status
        })
      })
      .catch((error) => ToastUtil.error(error))
      .finally(() => setLoading(false))
  }

  const handleUpdate = () => {
    setLoading(true);
    GroupService.update(groupId, data)
      .then(() => {
        ToastUtil.success("Group updated successfully");
      })
      .catch((error) => ToastUtil.error(error))
      .finally(() => {
        setLoading(false);
      })
  }

  return (
    <Fragment>
      <Seo title={"Update Group"}/>
      <PageHeader
        currentPage={"Update Group"}
        mainPage={"Update Group"}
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
            label={"Update"}
            onClick={handleUpdate}
            className="ti-btn-primary btn-wave ms-auto float-right"
          />
        </div>
      </FullWidthLayout>

    </Fragment>
  )
}

ProfileGroupUpdate.layout = LayoutConst.CONTENT;

export default ProfileGroupUpdate;
