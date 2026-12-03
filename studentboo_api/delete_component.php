<?php
    header("Access-Control-Allow-Origin: *");
    header("Content-Type: application/json; charset=utf-8");
    include "koneksi.php";

    if (isset($_POST['component_id'])) {
        $component_id = (int) $_POST['component_id'];

        try {
            $stmt0 = $c->prepare("SELECT id FROM components WHERE id = ?");
            $stmt0->bind_param("i", $component_id);
            $stmt0->execute();
            $result0 = $stmt0->get_result();
            if ($result0->num_rows == 0) {
                echo json_encode(array("result" => "ERROR", "message" => "Komponen tidak ditemukan"));
                die();
            }

            $stmt = $c->prepare("DELETE FROM components WHERE id = ?");
            $stmt->bind_param("i", $component_id);
            $stmt->execute();

            echo json_encode(array("result" => "SUCCESS"));

        } catch (Exception $e) {
            echo json_encode(array("result" => "ERROR", "message" => "Gagal menghapus komponen"));
        }

    } else {
        echo json_encode(array("result" => "ERROR", "message" => "component_id wajib dikirim"));
    }
?>