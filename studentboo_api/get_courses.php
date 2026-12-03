<?php
    header("Access-Control-Allow-Origin: *");
    header("Content-Type: application/json; charset=utf-8");
    include "koneksi.php";

    if (isset($_POST['user_id'])) {
        $user_id = (int) $_POST['user_id'];

        try {
            $sql = "SELECT c.id, c.nama, c.sks, c.jumlah_pertemuan, c.target_nisbi,
                           c.batas_lemah, c.batas_aman,
                           (SELECT COUNT(*) FROM items i
                             WHERE i.course_id = c.id) AS total_item,
                           (SELECT COUNT(*) FROM items i
                             WHERE i.course_id = c.id AND i.nilai IS NOT NULL) AS item_terisi,
                           (SELECT COUNT(*) FROM items i
                             WHERE i.course_id = c.id AND i.nilai < c.batas_lemah) AS jumlah_lemah
                    FROM courses c
                    WHERE c.user_id = ?
                    ORDER BY c.id";
            $stmt = $c->prepare($sql);
            $stmt->bind_param("i", $user_id);
            $stmt->execute();
            $result = $stmt->get_result();

            $array = array();
            while ($row = $result->fetch_assoc()) {
                $array[] = array(
                    "id"               => (int) $row['id'],
                    "nama"             => $row['nama'],
                    "sks"              => (int) $row['sks'],
                    "jumlah_pertemuan" => (int) $row['jumlah_pertemuan'],
                    "target_nisbi"     => $row['target_nisbi'],
                    "batas_lemah"      => (int) $row['batas_lemah'],
                    "batas_aman"       => (int) $row['batas_aman'],
                    "total_item"       => (int) $row['total_item'],
                    "item_terisi"      => (int) $row['item_terisi'],
                    "jumlah_lemah"     => (int) $row['jumlah_lemah']
                );
            }
            echo json_encode(array('result' => 'SUCCESS', 'data' => $array));

        } catch (Exception $e) {
            echo json_encode(array("result" => "ERROR", "message" => "Gagal mengambil data matkul"));
        }

    } else {
        echo json_encode(array("result" => "ERROR", "message" => "user_id wajib dikirim"));
    }
?>