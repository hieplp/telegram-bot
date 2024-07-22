import React, {Fragment, useMemo} from "react";
import DateUtil from "@/shared/utils/date.util";
import Link from "next/link";
import Profile from "@/shared/types/profile.t";
import Proxy from "@/shared/types/proxy.t";
import Shop from "@/shared/types/shop.t";
import Group from "@/shared/types/group.t";
import ProfileStatus from "@/shared/constants/ProfileStatus";

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
const ActionGroup = ({profileId}: { profileId?: string }) => {
  return (
    <Fragment>
      <Link
        aria-label="anchor"
        href="/components/apps/jobs/job-details/"
        className="ti-btn ti-btn-icon ti-btn-sm ti-btn-primary me-2"
      >
        <i className="ri-eye-line"></i>
      </Link>
      <Link
        aria-label="anchor"
        href={`/profile/${profileId}/update`}
        className="ti-btn ti-btn-icon ti-btn-sm ti-btn-info me-2"
      >
        <i className="ri-edit-line"></i>
      </Link>
      <Link
        aria-label="anchor"
        href="#!"
        className="ti-btn ti-btn-icon ti-btn-sm ti-btn-danger"
      >
        <i className="ri-delete-bin-line"></i>
      </Link>
    </Fragment>
  )
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

const StatusColumn = ({status}: { status?: string }) => {
  const color = useMemo(() => {
    if (status === ProfileStatus.ACTIVE) {
      return "text-success bg-success/10"
    } else if (status === ProfileStatus.INACTIVE) {
      return "text-danger bg-danger/10"
    } else {
      return "text-warning bg-warning/10"
    }
  }, [status])

  return (
    <span className={"badge text-md py-1 " + color}>
      {status}
    </span>
  )
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
interface ProxyCellProps {
  proxy?: Proxy
}

const ProxyCell = ({proxy}: ProxyCellProps) => {
  if (!proxy) {
    return <span className="text-danger">No Proxy</span>
  }
  return (
    <Link aria-label="anchor" href="#!" className="text-primary">
      {proxy.host}:{proxy.port}
    </Link>
  )
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
interface ShopCellProps {
  shop?: Shop
}

const ShopCell = ({shop}: ShopCellProps) => {
  if (!shop) {
    return <span className="text-danger">No Shop</span>
  }
  return (
    <Link aria-label="anchor" href="#!" className="text-primary">
      {shop.name}
    </Link>
  )
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

interface GroupCellProps {
  group?: Group,
}

const GroupCell = ({group}: GroupCellProps) => {
  if (!group) {
    return <span className="text-danger">No Group</span>
  }
  return (
    <Link aria-label="anchor" href="#!" className="text-primary">
      {group.name}
    </Link>
  )
}

// ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

interface ProfileTableProps {
  profiles: Profile[],
  currentPage: number
}

export default function ProfileTable({
                                       profiles,
                                       currentPage
                                     }: ProfileTableProps) {
  return (
    <div className="table-responsive">
      <table className="table table-hover whitespace-nowrap min-w-full">

        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        {/* Header */}
        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        <thead>
        <tr>
          <th scope="row" className="!ps-6">
            <input
              className="form-check-input"
              type="checkbox"
              defaultValue=""
              aria-label="..."
            />
          </th>
          <th scope="col" className="text-center">#</th>
          <th scope="col" className="text-center">Phone</th>
          <th scope="col" className="text-center">Proxy</th>
          <th scope="col" className="text-center">Group</th>
          <th scope="col" className="text-center">Shop</th>
          <th scope="col" className="text-center">Status</th>
          <th scope="col" className="text-center">Created Date</th>
          <th scope="col" className="text-center">Action</th>
        </tr>
        </thead>

        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        {/* Body */}
        {/* ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~ */}
        <tbody>
        {profiles?.map((profile, index) => (
          <tr
            className="border-t hover:bg-gray-200 dark:hover:bg-light"
            key={profile.profileId}
          >
            <td className="!ps-6">
              <input
                className="form-check-input"
                type="checkbox"
                aria-label="..."
                defaultValue=""
                defaultChecked
              />
            </td>
            <td className="">{index + 1 + ((currentPage - 1) * 10)}</td>
            <td className="text-center">{profile.phoneNumber}</td>
            <td className="text-center">
              <ProxyCell proxy={profile.proxy}/>
            </td>
            <td className="text-center">
              <GroupCell group={profile.group}/>
            </td>
            <td className="text-center">
              <ShopCell shop={profile.shop}/>
            </td>
            <td className="text-center">
              <StatusColumn status={profile.status}/>
            </td>
            <td className="text-center">{DateUtil.toFormattedString(profile.createdAt)}</td>
            <td className="text-center">
              <ActionGroup profileId={profile.profileId}/>
            </td>
          </tr>
        ))}
        </tbody>

      </table>
    </div>
  )
}
