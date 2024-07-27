// import Profile from "@/shared/types/profile.t";
// import React from "react";
//
// interface Column {
//   header: string;
//   accessor: any;
//   type: any;
// }
//
// interface CommonTableProps {
//   columns: Column[];
//   currentPage: number;
//   actionCell?: any;
//   children: any;
// }
//
// export default function CommonTable({
//                                       columns,
//                                       currentPage,
//                                       actionCell,
//   children
//                                     }: CommonTableProps) {
//   return (
//     <div className="table-responsive">
//       <table className="table table-hover whitespace-nowrap min-w-full">
//
//         <thead>
//         <tr>
//           <th scope="row" className="!ps-6">
//             <input
//               className="form-check-input"
//               type="checkbox"
//               defaultValue=""
//               aria-label="..."
//             />
//           </th>
//           <th scope="col" className="text-center">#</th>
//           {columns.map((column, index) => (
//             <th scope="col" className="text-center" key={index}>{column.header}</th>
//           ))}
//         </tr>
//         </thead>
//
//         <tbody>
//         {profiles.map((profile, index) => (
//           <tr
//             className="border-t hover:bg-gray-200 dark:hover:bg-light"
//             key={profile.profileId}
//           >
//
//             <td className="!ps-6">
//               <input
//                 className="form-check-input"
//                 type="checkbox"
//                 aria-label="..."
//                 defaultValue=""
//                 defaultChecked
//               />
//             </td>
//             <td className="">
//               {index + 1 + ((currentPage - 1) * 10)}
//             </td>
//
//             {children}
//             {/*{columns.map((column, index) => (*/}
//             {/*  <ProfileColumn profile={profile} column={column} key={index}/>*/}
//             {/*))}*/}
//
//             <td className="">
//               {actionCell}
//             </td>
//
//           </tr>
//         ))}
//         </tbody>
//
//       </table>
//     </div>
//   )
// }
