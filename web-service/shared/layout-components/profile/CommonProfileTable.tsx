import React from "react";
import Profile from "@/shared/types/profile.t";
import ProxyCell from "@/shared/layout-components/cell/ProxyCell";
import ShopCell from "@/shared/layout-components/cell/ShopCell";
import ProxyStatusCell from "@/shared/layout-components/cell/ProxyStatusCell";
import DateUtil from "@/shared/utils/date.util";
import GroupCell from "@/shared/layout-components/cell/GroupCell";
import Link from "next/link";


interface Column {
  header: string;
  accessor: any;
  type: any;
}

interface ProfileCellProps {
  profile: Profile;
  column: Column;
}

const ProfileColumn = ({
                         profile,
                         column
                       }: ProfileCellProps) => {
  if (column.accessor === "proxy") {
    return (
      <td className="text-center">
        <ProxyCell proxy={profile.proxy}/>
      </td>
    )
  }

  if (column.accessor === "shop") {
    return (
      <td className="text-center">
        <ShopCell shop={profile.shop}/>
      </td>
    )
  }

  if ((column.accessor === "group")) {
    return (
      <td className="text-center">
        <GroupCell group={profile.group}/>
      </td>
    )
  }

  if (column.accessor === "status") {
    return (
      <td className="text-center">
        <ProxyStatusCell status={profile.status}/>
      </td>
    )
  }

  const value = Object.getOwnPropertyDescriptor(profile, column.accessor)?.value;

  if (column.type === "date") {
    return (
      <td className="text-center">
        {DateUtil.toFormattedString(value)}
      </td>
    )
  }

  return (
    <td className="text-center">
      {value}
    </td>
  )
}

const ActionGroup = ({profileId}: { profileId?: string }) => {
  return (
    <>
      <Link
        aria-label="anchor"
        href={`/profile/${profileId}`}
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
    </>
  )
}

export const ColumnConst = {
  PROFILE_ID: {
    header: "ID",
    accessor: "profileId",
    type: "text",
  } as Column,
  PHONE: {
    header: "Phone",
    accessor: "phoneNumber",
    type: "text",
  } as Column,
  PROXY: {
    header: "Proxy",
    accessor: "proxy",
    type: ProxyCell,
  } as Column,
  GROUP: {
    header: "Group",
    accessor: "group",
    type: GroupCell,
  } as Column,
  SHOP: {
    header: "Shop",
    accessor: "shop",
    type: ShopCell,
  } as Column,
  STATUS: {
    header: "Status",
    accessor: "status",
    type: ProxyStatusCell,
  } as Column,
  CREATED_AT: {
    header: "Created At",
    accessor: "createdAt",
    type: "date",
  } as Column,
}

interface CommonProfileTable {
  columns: Column[];
  profiles: Profile[];
  currentPage: number;
}

export default function CommonProfileTable({
                                             columns,
                                             profiles,
                                             currentPage,
                                           }: CommonProfileTable) {
  return (
    <div className="table-responsive">
      <table className="table table-hover whitespace-nowrap min-w-full">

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
          {columns.map((column, index) => (
            <th scope="col" className="text-center" key={index}>{column.header}</th>
          ))}
        </tr>
        </thead>

        <tbody>
        {profiles.map((profile, index) => (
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
            <td className="">
              {index + 1 + ((currentPage - 1) * 10)}
            </td>

            {columns.map((column, index) => (
              <ProfileColumn profile={profile} column={column} key={index}/>
            ))}

            <td className="">
              <ActionGroup profileId={profile.profileId}/>
            </td>

          </tr>
        ))}
        </tbody>

      </table>
    </div>
  )
}
