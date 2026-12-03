<?php
    header("Access-Control-Allow-Origin: *");
    header("Content-Type: application/json; charset=utf-8");
    include "koneksi.php";

    if (isset($_POST['item_id']) && isset($_POST['judul']) && isset($_POST['nilai'])
        && isset($_POST['deadline']) && isset($_POST['materi']) && isset($_POST['link'])
        && isset($_POST['selesai'])) {

        $item_id = (int) $_POST['item_id'];
        $judul   = trim($_POST['judul']);
        $selesai = (int) $_POST['selesai'];

        $nilai = null;
        if ($_POST['nilai'] !== "") {
            $nilai = (float) $_POST['nilai'];
        }

        $deadline = null;
        if ($_POST['deadline'] !== "") {
            $deadline = $_POST['deadline'];
        }

        $materi = null;
        if ($_POST['materi'] !== "") {
            $materi = $_POST['materi'];
        }

        $link = null;
        if ($_POST['link'] !== "") {
            $link = $_POST['link'];
        }

        if ($selesai != 0) {
            $selesai = 1;
        }

        if ($judul == "") {
            echo json_encode(array("result" => "ERROR", "message" => "Judul wajib diisi"));
            die();
        }
        if ($nilai !== null && ($nilai < 0 || $nilai > 100)) {
            echo json_encode(array("result" => "ERROR", "message" => "Nilai harus 0 sampai 100"));
            die();
        }
        if ($deadline !== null && !preg_match('/^\d{4}-\d{2}-\d{2} \d{2}:\d{2}:\d{2}$/', $deadline)) {
            echo json_encode(array("result" => "ERROR", "message" => "Format deadline harus yyyy-MM-dd HH:mm:ss"));
            die();
        }

        try {
            $stmt0 = $c->prepare("SELECT id FROM items WHERE id = ?");
            $stmt0->bind_param("i", $item_id);
            $stmt0->execute();
            $result0 = $stmt0->get_result();
            if ($result0->num_rows == 0) {
                echo json_encode(array("result" => "ERROR", "message" => "Item tidak ditemukan"));
                die();
            }

            $stmt = $c->prepare("UPDATE items SET judul = ?, nilai = ?, deadline = ?,
                                 materi = ?, link = ?, selesai = ? WHERE id = ?");
            $stmt->bind_param("sdsssii", $judul, $nilai, $deadline, $materi, $link, $selesai, $item_id);
            $stmt->execute();

            echo json_encode(array("result" => "SUCCESS"));

        } catch (Exception $e) {
            echo json_encode(array("result" => "ERROR", "message" => "Gagal menyimpan item"));
        }

    } else {
        echo json_encode(array("result" => "ERROR", "message" => "Parameter item belum lengkap"));
    }
?>